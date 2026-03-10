"""
Part 2: Automated Refactoring Module
Detects design smells and generates refactored code using LLMs

This script:
- Takes specific Java files as input
- Uses LLM to detect design smells
- Generates COMPLETE refactored files
- Outputs structured data (JSON + Markdown) for PR generation
"""

import os
import json
from pathlib import Path
from datetime import datetime
from groq import Groq
import time
from dotenv import load_dotenv
import re

# Configuration
SOURCE_DIR = Path(os.path.join("app", "src", "main", "java", "org", "apache", "roller"))
OUTPUT_DIR = Path("./docs/Task-3C/refactoring_results")

# Groq Configuration
AVAILABLE_MODELS = [
    "llama-3.3-70b-versatile",
    "llama-3.1-70b-versatile",
    "mixtral-8x7b-32768",
]
RATE_LIMIT_DELAY = 1


class RefactoringModule:
    def __init__(self, api_key):
        """Initialize the refactoring module with Groq API"""
        self.client = Groq(api_key=api_key)
        self.model_name = None
        self._initialize_model()
        
    def _initialize_model(self):
        """Find a working Groq model"""
        print("\nInitializing Groq model...\n")
        for model_name in AVAILABLE_MODELS:
            try:
                print(f"  Testing: {model_name}")
                response = self.client.chat.completions.create(
                    model=model_name,
                    messages=[{"role": "user", "content": "Say OK"}],
                    max_tokens=10
                )
                if response.choices[0].message.content:
                    self.model_name = model_name
                    print(f"  [SUCCESS] Using model: {model_name}\n")
                    return
            except Exception as e:
                print(f"  [FAILED] {str(e)[:80]}")
                continue
        
        raise Exception("Could not initialize any Groq model")
    
    def read_file_content(self, file_path):
        """Read Java file content"""
        try:
            with open(file_path, 'r', encoding='utf-8') as f:
                return f.read()
        except Exception as e:
            print(f"Error reading {file_path}: {e}")
            return None
    
    def detect_design_smells(self, file_path, content):
        """Use Groq to detect design smells"""
        prompt = f"""You are an expert Java code reviewer. Analyze the following Java file for design smells and code quality issues.

File: {file_path.name}

Code:
```java
{content}
```

Please analyze this code and identify:
1. Design smells (e.g., God Class, Long Method, Feature Envy, Data Clumps, etc.)
2. Code quality issues (e.g., complexity, coupling, cohesion)
3. SOLID principle violations
4. Any other architectural or design problems

For each issue found, provide:
- The specific design smell or issue name
- Location (method/class name, approximate line numbers if possible)
- Severity (High/Medium/Low)
- Brief explanation of why it's a problem

Return your analysis in JSON format:
{{
  "file_name": "filename.java",
  "total_issues": <number>,
  "design_smells": [
    {{
      "smell_type": "name of smell",
      "location": "class/method name",
      "severity": "High/Medium/Low",
      "description": "explanation"
    }}
  ],
  "overall_assessment": "brief summary"
}}

If no significant issues are found, return a JSON with total_issues: 0 and empty design_smells array.
IMPORTANT: 
- Return ONLY valid JSON, no other text before or after
- Do NOT use markdown code blocks
- Replace all newlines in string values with spaces
- Ensure all strings are properly escaped
"""
        
        try:
            response = self.client.chat.completions.create(
                model=self.model_name,
                messages=[{"role": "user", "content": prompt}],
                temperature=0.3,
                max_tokens=1200
            )
            return self._parse_json_response(response.choices[0].message.content)
        except Exception as e:
            print(f"Error detecting smells: {e}")
            return None
    
    def generate_refactoring(self, file_path, content, design_smells):
        """Use Groq to generate complete refactored file"""
        if not design_smells or design_smells.get('total_issues', 0) == 0:
            return {
                "has_refactoring": False,
                "message": "No significant issues detected"
            }
        
        smells_summary = json.dumps(design_smells['design_smells'], indent=2)
        total_issues = design_smells.get('total_issues', 0)
        
        prompt = f"""You are an expert Java refactoring assistant. You need to produce a COMPLETE, FULLY REFACTORED version of the Java file below.

File: {file_path.name}

ORIGINAL CODE:
```java
{content}
```

IDENTIFIED DESIGN SMELLS:
{smells_summary}

YOUR TASK:
Generate the COMPLETE refactored Java file that addresses the {total_issues} design smells identified above.

IMPORTANT CONSTRAINTS:
You are refactoring a SINGLE FILE. You CANNOT:
- Create new separate files or classes (unless they are private inner classes that genuinely help)
- Move code to other existing files
- Change the public API or method signatures (this would break existing code)
- Extract classes into separate files

You CAN:
- Extract private methods to reduce method length
- Rename variables/methods for clarity
- Simplify logic and reduce nesting
- Remove code duplication within this file
- Add comments and documentation
- Reorganize code within the same class
- Use private inner classes ONLY if they genuinely encapsulate complexity (not just to move fields around)

CRITICAL REALISM GUIDELINES:
1. God Class: In a single file, you CANNOT fully fix this. Mark as "Partially Mitigated" if you:
   - Extract helper methods
   - Add clear documentation/comments separating concerns
   Be honest: "Cannot be fully fixed without creating separate service classes in new files"

2. Feature Envy: If a method uses another class heavily, you CANNOT move it. Mark as "Not Fixed"
   Be honest: "Would require moving the method to class X, which is beyond single-file scope"

3. Long Method: This CAN often be "Fully Fixed" by:
   - Extracting private helper methods
   - Simplifying logic
   - Reducing nesting

4. Code Duplication: This CAN often be "Fully Fixed" by:
   - Extracting common logic into private methods
   - Using helper methods

5. Data Clumps: Creating a parameter object (inner class) often does NOT truly fix the smell - it just moves it.
   Be honest: "Partially Mitigated by grouping parameters, but this is cosmetic"

REQUIREMENTS:
1. Return the ENTIRE refactored file (not snippets)
2. Include package declaration and ALL imports
3. Include ALL classes, methods, and fields from the original
4. Make REALISTIC, PRACTICAL improvements
5. Maintain the same functionality and public API
6. Use proper Java formatting (4-space indentation)
7. Add comments explaining refactoring changes
8. Be HONEST about what can and cannot be fixed in a single file

Return in JSON format:
{{{{
  "refactored_complete_file": "THE COMPLETE REFACTORED JAVA CODE HERE",
  "refactoring_summary": "Brief summary of REALISTIC refactorings applied",
  "changes_made": "Detailed list of ACTUAL changes made (be specific about method extractions, etc.)",
  "expected_benefits": "Realistic benefits (e.g., 'Reduced method length', 'Improved readability')",
  "smell_resolution": [
    {{{{
      "smell_type": "exact name of the design smell",
      "resolution_status": "Fully Fixed | Partially Mitigated | Not Fixed",
      "justification": "HONEST, CONCRETE explanation. Examples:
        - Fully Fixed: 'Extracted 3 helper methods, reduced method from 80 to 25 lines'
        - Partially Mitigated: 'Added helper methods and comments, but class still has 5+ responsibilities that would need separate files to fully fix'
        - Not Fixed: 'This method accesses UserService heavily and should be moved there, which requires a separate file'"
    }}}}
  ]
}}}}

CRITICAL:
- refactored_complete_file MUST be the ENTIRE, COMPILABLE Java file. It must preserve all original functionality and be compilable.
- If refactoring introduces calls to methods that throw checked exceptions
  (e.g., getWriter(), IO operations), you MUST either:
  (a) handle the exception with try/catch that preserves original behavior, OR
  (b) declare the same checked exceptions as the original method signature.
- Do NOT produce code that would fail Java compilation.
- The refactored code must be behaviorally equivalent to the original:
  - Same return values
  - Same HTTP status codes and error handling
  - Same null-handling and control flow
- Do NOT replace error responses with thrown runtime exceptions.
- Mark a smell as "Fully Fixed" ONLY if its defining structural cause
  is completely eliminated in this file.
- Moving code into helper methods does NOT fully fix:
  - God Class
  - SRP violations
  - OCP violations
  unless responsibilities are truly separated.
- DO NOT create elaborate inner classes just to claim you "fixed" God Class - be honest
- Focus on PRACTICAL improvements: method extraction, clarity, documentation
- Be REALISTIC about resolution status - most God Class smells cannot be fully fixed in one file
- Prefer "Partially Mitigated" with honest justification over false "Fully Fixed" claims
- Return ONLY valid JSON
- Do not introduce new runtime exceptions for input validation. Preserve original behavior: respond with appropriate HTTP error codes.
- Do NOT alter core business logic or algorithms.
  Refactoring must be limited to structural improvements
  (e.g., method extraction, renaming, reorganization)
  without changing computational behavior, loop conditions,
  retry logic, or data processing semantics.
"""
        
        try:
            response = self.client.chat.completions.create(
                model=self.model_name,
                messages=[{"role": "user", "content": prompt}],
                temperature=0.2,
                max_tokens=6000
            )
            result = self._parse_json_response(response.choices[0].message.content)
            if result:
                result["has_refactoring"] = True
            return result
        except Exception as e:
            print(f"Error generating refactoring: {e}")
            return None
    
    def _parse_json_response(self, response_text):
        """Extract and parse JSON from LLM response"""
        text = response_text.strip()
        
        if text.startswith("```json"):
            text = text[7:]
        elif text.startswith("```"):
            text = text[3:]
        
        if text.endswith("```"):
            text = text[:-3]
        
        text = text.strip()
        
        strategies = [
            lambda t: json.loads(t, strict=False),
            lambda t: json.loads(re.search(r'\{.*\}', t, re.DOTALL).group(0), strict=False) if re.search(r'\{.*\}', t, re.DOTALL) else None,
            lambda t: json.loads(t.replace('\n', ' ').replace('\r', ' ').replace('\t', ' '), strict=False),
        ]
        
        for i, strategy in enumerate(strategies):
            try:
                result = strategy(text)
                if result:
                    return result
            except Exception as e:
                if i == len(strategies) - 1:
                    print(f"JSON parsing error: {e}")
                    print(f"Response (first 800 chars): {text[:800]}...")
                continue
        
        return None
    
    def process_file(self, file_path):
        """Process a single file and return refactoring data"""
        print(f"\n{'='*80}")
        print(f"Processing: {file_path}")
        print(f"{'='*80}")
        
        content = self.read_file_content(file_path)
        if not content:
            return None
        
        print(f"File size: {len(content)} characters")
        
        # Detect design smells
        print("\n[1/2] Detecting design smells...")
        design_smells = self.detect_design_smells(file_path, content)
        
        if not design_smells:
            print("Failed to detect design smells")
            return None
        
        issues_count = design_smells.get('total_issues', 0)
        print(f"Found {issues_count} design smell(s)")
        
        time.sleep(RATE_LIMIT_DELAY)
        
        # Generate refactoring
        print("\n[2/2] Generating refactoring suggestions...")
        refactoring = self.generate_refactoring(file_path, content, design_smells)
        
        if not refactoring:
            print("Failed to generate refactoring")
            return None
        
        if refactoring.get('has_refactoring', False):
            file_size = len(refactoring.get('refactored_complete_file', ''))
            print(f"Generated complete refactored file ({file_size} characters)")
        
        # Prepare output data
        result = {
            'file_name': file_path.name,
            'full_path': str(file_path),
            'relative_path': str(file_path.relative_to(SOURCE_DIR)),
            'model_used': self.model_name,
            'timestamp': datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
            'design_smells': design_smells,
            'refactoring': refactoring
        }
        
        print(f"\n[SUCCESS] File processed successfully")
        
        return result
    
    def generate_markdown_report(self, results):
        """Generate markdown report for PR"""
        md_lines = []
        
        md_lines.append("# Automated Refactoring Report\n")
        md_lines.append(f"**Generated:** {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}\n")
        md_lines.append(f"**Model Used:** {self.model_name}\n")
        md_lines.append(f"**Files Analyzed:** {len(results)}\n\n")
        md_lines.append("---\n\n")
        
        for file_data in results:
            md_lines.append(f"## File: `{file_data['relative_path']}`\n\n")
            md_lines.append(f"**Full Path:** `{file_data['full_path']}`\n\n")
            
            # Design Smells
            md_lines.append("### Design Smells Detected\n\n")
            design_smells = file_data['design_smells']
            
            if design_smells and design_smells.get('total_issues', 0) > 0:
                md_lines.append(f"**Total Issues:** {design_smells['total_issues']}\n\n")
                md_lines.append(f"**Overall Assessment:** {design_smells.get('overall_assessment', 'N/A')}\n\n")
                
                for idx, smell in enumerate(design_smells.get('design_smells', []), 1):
                    md_lines.append(f"#### {idx}. {smell.get('smell_type', 'Unknown')}\n\n")
                    md_lines.append(f"- **Location:** {smell.get('location', 'N/A')}\n")
                    md_lines.append(f"- **Severity:** {smell.get('severity', 'N/A')}\n")
                    md_lines.append(f"- **Description:** {smell.get('description', 'N/A')}\n\n")
            else:
                md_lines.append("No significant design smells detected.\n\n")
            
            # Refactoring
            md_lines.append("### Refactoring Applied\n\n")
            refactoring = file_data['refactoring']
            
            if refactoring and refactoring.get('has_refactoring', False):
                # Summary of what was done
                if refactoring.get('refactoring_summary'):
                    md_lines.append("**Refactoring Summary:**\n\n")
                    md_lines.append(f"{refactoring.get('refactoring_summary')}\n\n")
                
                # Detailed changes
                if refactoring.get('changes_made'):
                    md_lines.append("**Changes Made:**\n\n")
                    md_lines.append(f"{refactoring.get('changes_made')}\n\n")
                
                # Smell Resolution Status
                if refactoring.get('smell_resolution'):
                    md_lines.append("### Smell Resolution Status\n\n")
                    md_lines.append("| Design Smell | Resolution Status | Justification |\n")
                    md_lines.append("|--------------|-------------------|---------------|\n")
                    
                    for resolution in refactoring.get('smell_resolution', []):
                        smell_type = resolution.get('smell_type', 'Unknown')
                        status = resolution.get('resolution_status', 'Unknown')
                        justification = resolution.get('justification', 'N/A').replace('\n', ' ')
                        
                        # Add emoji indicators
                        if status == "Fully Fixed":
                            status_display = "✓ Fully Fixed"
                        elif status == "Partially Mitigated":
                            status_display = "~ Partially Mitigated"
                        elif status == "Not Fixed":
                            status_display = "✗ Not Fixed"
                        else:
                            status_display = status
                        
                        md_lines.append(f"| {smell_type} | {status_display} | {justification} |\n")
                    
                    md_lines.append("\n")
                
                # Expected benefits
                if refactoring.get('expected_benefits'):
                    md_lines.append("**Expected Benefits:**\n\n")
                    md_lines.append(f"{refactoring.get('expected_benefits')}\n\n")
                
                # Complete refactored file
                if refactoring.get('refactored_complete_file'):
                    md_lines.append("### Complete Refactored File\n\n")
                    md_lines.append("```java\n")
                    md_lines.append(refactoring.get('refactored_complete_file'))
                    md_lines.append("\n```\n\n")
            else:
                md_lines.append("No refactoring needed.\n\n")
            
            md_lines.append("---\n\n")
        
        return ''.join(md_lines)
    
    def save_results(self, results):
        """Save results as JSON and Markdown"""
        OUTPUT_DIR.mkdir(parents=True, exist_ok=True)
        timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
        
        # Save JSON
        json_path = OUTPUT_DIR / f"refactoring_{timestamp}.json"
        with open(json_path, 'w', encoding='utf-8') as f:
            json.dump(results, f, indent=2)
        
        # Save Markdown
        md_path = OUTPUT_DIR / f"refactoring_{timestamp}.md"
        markdown = self.generate_markdown_report(results)
        with open(md_path, 'w', encoding='utf-8') as f:
            f.write(markdown)
        
        print(f"\n{'='*80}")
        print("Results saved:")
        print(f"  JSON: {json_path}")
        print(f"  Markdown: {md_path}")
        print(f"{'='*80}\n")
        
        return json_path, md_path


def main():
    """Main entry point for testing with specific files"""
    load_dotenv()
    
    # Test files
    test_files = [
        Path("app/src/main/java/org/apache/roller/planet/util/MailUtil.java"),
        Path("app/src/main/java/org/apache/roller/weblogger/webservices/tagdata/TagDataServlet.java"),
    ]
    
    # Initialize module
    api_key = os.getenv('GROQ_API_KEY')
    if not api_key:
        print("\nError: GROQ_API_KEY not found in environment variables!")
        return
    
    module = RefactoringModule(api_key)
    
    print(f"\n{'='*80}")
    print("AUTOMATED REFACTORING MODULE - TESTING")
    print(f"{'='*80}")
    print(f"Model: {module.model_name}")
    print(f"Files to process: {len(test_files)}")
    print(f"{'='*80}\n")
    
    # Process files
    results = []
    for idx, file_path in enumerate(test_files, 1):
        if not file_path.exists():
            print(f"\n[WARNING] File not found: {file_path}")
            continue
        
        print(f"\n{'#'*80}")
        print(f"FILE {idx}/{len(test_files)}")
        print(f"{'#'*80}")
        
        result = module.process_file(file_path)
        if result:
            results.append(result)
        
        if idx < len(test_files):
            time.sleep(RATE_LIMIT_DELAY)
    
    # Save results
    if results:
        module.save_results(results)
        print(f"\nProcessed {len(results)}/{len(test_files)} files successfully")
    else:
        print("\nNo files were processed successfully")


if __name__ == "__main__":
    main()