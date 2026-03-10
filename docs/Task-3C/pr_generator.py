"""
Part 3: Pull Request Generator
Automatically creates Pull Requests with refactoring suggestions

This script:
- Takes refactoring results from Part 2 (which now includes complete refactored files)
- Creates a new branch
- Commits the complete refactored files to the branch
- Generates a detailed PR description
- Creates the PR on GitHub with all refactoring information
"""

import os
import json
from pathlib import Path
from datetime import datetime
from dotenv import load_dotenv
import requests
import base64

# Configuration
GITHUB_REPO_OWNER = "serc-courses" 
GITHUB_REPO_NAME = "project-1-team-22"  
BASE_BRANCH = "master" 
REFACTORING_RESULTS_DIR = Path("./docs/Task-3C/refactoring_results")


class PRGenerator:
    def __init__(self, github_token, repo_owner, repo_name):
        """Initialize PR generator with GitHub credentials"""
        self.token = github_token
        self.repo_owner = repo_owner
        self.repo_name = repo_name
        self.base_url = f"https://api.github.com/repos/{repo_owner}/{repo_name}"
        self.headers = {
            "Authorization": f"token {github_token}",
            "Accept": "application/vnd.github.v3+json"
        }
    
    def load_refactoring_results(self, json_path):
        """Load refactoring results from JSON file"""
        try:
            with open(json_path, 'r', encoding='utf-8') as f:
                return json.load(f)
        except Exception as e:
            print(f"Error loading results: {e}")
            return None
    
    def create_branch(self, branch_name):
        """Create a new branch for the refactoring"""
        # Get the SHA of the base branch
        ref_url = f"{self.base_url}/git/refs/heads/{BASE_BRANCH}"
        response = requests.get(ref_url, headers=self.headers)
        
        if response.status_code != 200:
            print(f"Error getting base branch: {response.status_code}")
            print(response.text)
            return None
        
        base_sha = response.json()['object']['sha']
        
        # Create new branch
        create_ref_url = f"{self.base_url}/git/refs"
        data = {
            "ref": f"refs/heads/{branch_name}",
            "sha": base_sha
        }
        
        response = requests.post(create_ref_url, json=data, headers=self.headers)
        
        if response.status_code == 201:
            print(f"[SUCCESS] Created branch: {branch_name}")
            return branch_name
        elif response.status_code == 422:
            print(f"[INFO] Branch {branch_name} already exists")
            return branch_name
        else:
            print(f"Error creating branch: {response.status_code}")
            print(response.text)
            return None
    
    def get_file_sha(self, file_path, branch):
        """Get the SHA of a file in the repository"""
        url = f"{self.base_url}/contents/{file_path}?ref={branch}"
        response = requests.get(url, headers=self.headers)
        
        if response.status_code == 200:
            return response.json()['sha']
        return None
    
    def commit_file_to_branch(self, file_path, content, branch, commit_message):
        """Commit a single file to the branch"""
        # Get current file SHA if it exists
        file_sha = self.get_file_sha(file_path, branch)
        
        # Encode content
        content_encoded = base64.b64encode(content.encode('utf-8')).decode('utf-8')
        
        # Commit file
        url = f"{self.base_url}/contents/{file_path}"
        data = {
            "message": commit_message,
            "content": content_encoded,
            "branch": branch
        }
        
        if file_sha:
            data["sha"] = file_sha
        
        response = requests.put(url, json=data, headers=self.headers)
        
        if response.status_code in [200, 201]:
            return True
        else:
            print(f"Error committing {file_path}: {response.status_code}")
            print(response.text)
            return False
    
    def commit_refactored_files(self, branch_name, results):
        """Commit refactored files from Part 2 results to the branch"""
        print(f"\nCommitting refactored files to branch: {branch_name}")
        
        committed_count = 0
        
        for file_data in results:
            # Check if refactoring was done
            if not file_data['refactoring'].get('has_refactoring', False):
                print(f"  [SKIP] {file_data['file_name']} - no refactoring needed")
                continue
            
            # Get the complete refactored file
            refactored_content = file_data['refactoring'].get('refactored_complete_file')
            if not refactored_content:
                print(f"  [SKIP] {file_data['file_name']} - no refactored content")
                continue
            
            # Get the relative path for committing
            # The full_path is like: app/src/main/java/org/apache/roller/...
            # We need this exact path for GitHub API
            file_path = file_data['full_path']
            
            # Commit to branch
            commit_msg = f"Refactor: Fix {file_data['design_smells'].get('total_issues', 0)} design smells in {file_data['file_name']}"
            
            print(f"  Committing: {file_path}")
            if self.commit_file_to_branch(file_path, refactored_content, branch_name, commit_msg):
                committed_count += 1
                print(f"    [SUCCESS]")
            else:
                print(f"    [FAILED]")
        
        print(f"\n[SUCCESS] Committed {committed_count}/{len(results)} files")
        return committed_count
    
    def generate_pr_title(self, results):
        """Generate a concise PR title"""
        num_files = len(results)
        total_issues = sum(r['design_smells'].get('total_issues', 0) for r in results)
        
        return f"[Refactoring] Fix {total_issues} design smells across {num_files} files"
    
    def generate_pr_body(self, results):
        """Generate detailed PR description"""
        lines = []
        
        lines.append("## Automated Refactoring - Design Smell Fixes\n")
        lines.append(f"**Generated by:** LLM-based Refactoring Pipeline\n")
        lines.append(f"**Date:** {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}\n")
        lines.append(f"**Model:** {results[0]['model_used']}\n\n")
        
        # Summary
        num_files = len(results)
        total_issues = sum(r['design_smells'].get('total_issues', 0) for r in results)
        files_refactored = sum(1 for r in results if r['refactoring'].get('has_refactoring', False))
        
        lines.append("### Summary\n\n")
        lines.append(f"- **Files Analyzed:** {num_files}\n")
        lines.append(f"- **Files Refactored:** {files_refactored}\n")
        lines.append(f"- **Design Smells Fixed:** {total_issues}\n\n")
        
        # Metrics
        lines.append("### Metrics\n\n")
        lines.append("| File | Issues | Severity Distribution |\n")
        lines.append("|------|--------|----------------------|\n")
        
        for result in results:
            file_name = result['file_name']
            issues = result['design_smells'].get('total_issues', 0)
            
            smells = result['design_smells'].get('design_smells', [])
            high = sum(1 for s in smells if s.get('severity') == 'High')
            medium = sum(1 for s in smells if s.get('severity') == 'Medium')
            low = sum(1 for s in smells if s.get('severity') == 'Low')
            
            severity_dist = f"H:{high} M:{medium} L:{low}"
            lines.append(f"| {file_name} | {issues} | {severity_dist} |\n")
        
        lines.append("\n")
        
        # Detailed changes per file
        lines.append("### Detailed Changes\n\n")
        
        for result in results:
            lines.append(f"#### {result['relative_path']}\n\n")
            
            # Design smells
            lines.append("**Design Smells Detected:**\n\n")
            for idx, smell in enumerate(result['design_smells'].get('design_smells', []), 1):
                lines.append(f"{idx}. **{smell.get('smell_type')}** ")
                lines.append(f"({smell.get('severity')} severity)\n")
                lines.append(f"   - Location: `{smell.get('location')}`\n")
                lines.append(f"   - {smell.get('description')}\n\n")
            
            # Refactoring applied
            lines.append("**Refactoring Applied:**\n\n")
            refactoring = result['refactoring']
            
            if refactoring.get('refactoring_summary'):
                lines.append(f"{refactoring['refactoring_summary']}\n\n")
            
            if refactoring.get('changes_made'):
                lines.append("**Specific Changes:**\n\n")
                lines.append(f"{refactoring['changes_made']}\n\n")
            
            # Expected benefits
            if result['refactoring'].get('expected_benefits'):
                lines.append("**Expected Benefits:**\n\n")
                lines.append(f"{result['refactoring']['expected_benefits']}\n\n")
            
            lines.append("---\n\n")
        
        # Testing notes
        lines.append("### Testing & Verification\n\n")
        lines.append("- [ ] Code compiles successfully\n")
        lines.append("- [ ] All existing tests pass\n")
        lines.append("- [ ] Refactored code maintains original functionality\n")
        lines.append("- [ ] Code quality metrics improved\n\n")
        
        # Footer
        lines.append("---\n\n")
        lines.append("*This PR was automatically generated by the LLM-based Refactoring Pipeline.*\n")
        lines.append("*Please review all changes carefully before merging.*\n")
        
        return ''.join(lines)
    
    def create_pull_request(self, branch_name, results):
        """Create a pull request"""
        title = self.generate_pr_title(results)
        body = self.generate_pr_body(results)
        
        pr_url = f"{self.base_url}/pulls"
        data = {
            "title": title,
            "body": body,
            "head": branch_name,
            "base": BASE_BRANCH
        }
        
        response = requests.post(pr_url, json=data, headers=self.headers)
        
        if response.status_code == 201:
            pr_data = response.json()
            print(f"\n[SUCCESS] Pull Request created!")
            print(f"PR URL: {pr_data['html_url']}")
            print(f"PR Number: #{pr_data['number']}")
            return pr_data
        else:
            print(f"\nError creating PR: {response.status_code}")
            print(response.text)
            return None
    
    def add_pr_labels(self, pr_number, labels):
        """Add labels to the pull request"""
        labels_url = f"{self.base_url}/issues/{pr_number}/labels"
        data = {"labels": labels}
        
        response = requests.post(labels_url, json=data, headers=self.headers)
        
        if response.status_code == 200:
            print(f"[SUCCESS] Added labels: {', '.join(labels)}")
        else:
            print(f"Warning: Could not add labels: {response.status_code}")
    
    def generate_pr_from_results(self, json_path):
        """Main workflow: Load results, commit files, and create PR"""
        print(f"\n{'='*80}")
        print("PULL REQUEST GENERATOR")
        print(f"{'='*80}")
        print(f"Repository: {self.repo_owner}/{self.repo_name}")
        print(f"Base Branch: {BASE_BRANCH}")
        print(f"Results File: {json_path}")
        print(f"{'='*80}\n")
        
        # Load results
        print("[1/5] Loading refactoring results...")
        results = self.load_refactoring_results(json_path)
        if not results:
            print("Failed to load results")
            return None
        
        print(f"Loaded results for {len(results)} file(s)")
        
        # Create branch
        print("\n[2/5] Creating branch...")
        timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
        branch_name = f"refactor/llm-automated-{timestamp}"
        
        if not self.create_branch(branch_name):
            print("Failed to create branch")
            return None
        
        # Commit refactored files to branch
        print("\n[3/5] Committing refactored files to branch...")
        committed_count = self.commit_refactored_files(branch_name, results)
        
        if committed_count == 0:
            print("[WARNING] No files were committed to the branch")
            print("Make sure Part 2 generated complete refactored files")
        
        # Create PR
        print("\n[4/5] Creating pull request...")
        pr = self.create_pull_request(branch_name, results)
        
        if not pr:
            print("Failed to create pull request")
            return None
        
        # Add labels
        print("\n[5/5] Adding labels...")
        labels = ["refactoring", "automated", "code-quality"]
        self.add_pr_labels(pr['number'], labels)
        
        print(f"\n{'='*80}")
        print("PR GENERATION COMPLETE")
        print(f"{'='*80}")
        print(f"Branch: {branch_name}")
        print(f"Files committed: {committed_count}")
        print(f"View PR: {pr['html_url']}")
        print(f"{'='*80}\n")
        
        return pr


def get_latest_refactoring_results():
    """Find the most recent refactoring results file"""
    if not REFACTORING_RESULTS_DIR.exists():
        return None
    
    json_files = list(REFACTORING_RESULTS_DIR.glob("refactoring_*.json"))
    if not json_files:
        return None
    
    # Sort by modification time and get the latest
    latest = max(json_files, key=lambda p: p.stat().st_mtime)
    return latest


def main():
    """Main entry point"""
    load_dotenv()
    
    # Get GitHub token
    github_token = os.getenv('GITHUB_TOKEN')
    if not github_token:
        print("\nError: GITHUB_TOKEN not found in environment variables!")
        print("Please add your GitHub Personal Access Token to .env file")
        print("Get token from: https://github.com/settings/tokens")
        print("Required permissions: repo (full control)")
        return
    
    # Get latest results or use specified path
    results_file = get_latest_refactoring_results()
    
    if not results_file:
        print("\nError: No refactoring results found!")
        print(f"Please run part2_refactoring_module.py first")
        print(f"Looking in: {REFACTORING_RESULTS_DIR}")
        return
    
    print(f"\nUsing results file: {results_file}")
    
    # Create PR
    pr_gen = PRGenerator(github_token, GITHUB_REPO_OWNER, GITHUB_REPO_NAME)
    pr_gen.generate_pr_from_results(results_file)


if __name__ == "__main__":
    main()