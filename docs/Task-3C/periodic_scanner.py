"""
Part 1: Periodic Repository Scanner
Scans the GitHub repository periodically for potential design smells

This script:
- Runs on a schedule (configurable interval)
- Scans Java files in the repository (FULL scan at least once, then optional sampling)
- Identifies files that need refactoring (heuristic indicators)
- Outputs a list of files to process
"""

import os
import json
from pathlib import Path
from datetime import datetime
import time
import random

# Configuration
SOURCE_DIR = Path(os.path.join("app", "src", "main", "java", "org", "apache", "roller"))
OUTPUT_DIR = Path("./docs/Task-3C/scan_results")
SCAN_INTERVAL = 3600  # Scan every hour (in seconds)

# Scan mode controls
FULL_SCAN_ON_FIRST_RUN = False   # True => scan entire repo on scan #1
SCAN_FULL_REPO = False          # True => scan entire repo every scan; False => sample per scan

# File filtering
EXCLUDE_PATTERNS = [
    "*Test.java",
    "package-info.java",
    "**/generated/**",
]

# Scanning configuration (used only when sampling)
FILES_PER_SCAN = 5   # How many files to queue for refactoring each scan
RANDOM_SEED = 42     # For consistent selection


class RepositoryScanner:
    def __init__(self):
        """Initialize the repository scanner"""
        self.scan_count = 0
        OUTPUT_DIR.mkdir(parents=True, exist_ok=True)

    def get_java_files(self):
        """Get all Java files from the repository"""
        java_files = []

        for file_path in SOURCE_DIR.rglob("*.java"):
            if file_path.is_file():
                # Check if it should be excluded
                should_exclude = False
                for exclude_pattern in EXCLUDE_PATTERNS:
                    if exclude_pattern and file_path.match(exclude_pattern):
                        should_exclude = True
                        break
                if not should_exclude:
                    java_files.append(file_path)

        return java_files

    def select_files_for_scan(self, all_files, count):
        """Select files to scan using random selection with seed"""
        random.seed(RANDOM_SEED + self.scan_count)  # Different seed each scan
        return random.sample(all_files, min(count, len(all_files)))

    def analyze_file_basic(self, file_path):
        """Basic analysis without LLM - just gather metrics and smell indicators"""
        try:
            with open(file_path, "r", encoding="utf-8") as f:
                content = f.read()

            lines = content.split("\n")
            num_lines = len(lines)

            # NOTE: simple heuristic count; not a real parser
            num_methods = (
                content.count("public ")
                + content.count("private ")
                + content.count("protected ")
            )
            num_classes = content.count("class ") + content.count("interface ")

            # Simple heuristics for potential smells
            potential_issues = []

            if num_lines > 500:
                potential_issues.append("Large file (>500 lines)")

            if num_methods > 20:
                potential_issues.append("Many methods (>20)")

            # Check for long methods (very rough heuristic)
            in_method = False
            method_lines = 0
            for line in lines:
                if any(k in line for k in ["public ", "private ", "protected "]) and "(" in line:
                    in_method = True
                    method_lines = 0
                elif in_method:
                    method_lines += 1
                    # crude end detection
                    # eg failure: will count "}" in if-else block as end of the method - just a heuristic.
                    if "}" in line:
                        if method_lines > 50:
                            potential_issues.append("Long method detected (>50 lines)")
                        in_method = False

            priority = (
                "High" if len(potential_issues) >= 2
                else "Medium" if potential_issues
                else "Low"
            )

            return {
                "file_path": str(file_path),
                "relative_path": str(file_path.relative_to(SOURCE_DIR)),
                "num_lines": num_lines,
                "num_methods": num_methods,
                "num_classes": num_classes,
                "potential_issues": potential_issues,
                "priority": priority,
            }

        except Exception as e:
            print(f"Error analyzing {file_path}: {e}")
            return None

    def perform_scan(self):
        """Perform a single scan of the repository"""
        self.scan_count += 1
        timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")

        print(f"\n{'='*80}")
        print(f"SCAN #{self.scan_count} - {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
        print(f"{'='*80}")

        # Get all Java files
        all_files = self.get_java_files()
        print(f"Total Java files in repository: {len(all_files)}")

        # Decide scan mode for this run
        if FULL_SCAN_ON_FIRST_RUN and self.scan_count == 1:
            selected_files = all_files
            scan_mode = "FULL (first-run baseline)"
        else:
            if SCAN_FULL_REPO:
                selected_files = all_files
                scan_mode = "FULL"
            else:
                selected_files = self.select_files_for_scan(all_files, FILES_PER_SCAN)
                scan_mode = f"SAMPLED ({len(selected_files)} files)"

        print(f"Scan mode: {scan_mode}")
        print(f"Selected {len(selected_files)} files for analysis")

        # Analyze selected files
        scan_results = []
        for idx, file_path in enumerate(selected_files, 1):
            rel = file_path.relative_to(SOURCE_DIR)
            print(f"\n[{idx}/{len(selected_files)}] Analyzing: {rel}")
            analysis = self.analyze_file_basic(file_path)
            if analysis:
                scan_results.append(analysis)
                print(f"  Lines: {analysis['num_lines']}, Methods: {analysis['num_methods']}, Classes: {analysis['num_classes']}")
                print(f"  Priority: {analysis['priority']}")
                if analysis["potential_issues"]:
                    print(f"  Issues: {', '.join(analysis['potential_issues'])}")

        # Save scan results
        scan_output = {
            "scan_number": self.scan_count,
            "timestamp": timestamp,
            "scan_mode": scan_mode,
            "total_files_in_repo": len(all_files),
            "total_files_scanned": len(scan_results),
            "files": scan_results,
        }

        output_file = OUTPUT_DIR / f"scan_{timestamp}.json"
        with open(output_file, "w", encoding="utf-8") as f:
            json.dump(scan_output, f, indent=2)

        print(f"\n{'='*80}")
        print(f"Scan complete! Results saved to: {output_file}")
        print(f"{'='*80}\n")

        return scan_output

    def run_periodic_scans(self, num_scans=None):
        """Run periodic scans - runs forever if num_scans is None"""
        print(f"\n{'='*80}")
        print("PERIODIC REPOSITORY SCANNER")
        print(f"{'='*80}")
        print(f"Source Directory: {SOURCE_DIR}")
        print(f"Output Directory: {OUTPUT_DIR}")
        print(f"Scan Interval: {SCAN_INTERVAL} seconds ({SCAN_INTERVAL/60:.1f} minutes)")
        print(f"Files per scan (sampling): {FILES_PER_SCAN}")
        print(f"FULL_SCAN_ON_FIRST_RUN: {FULL_SCAN_ON_FIRST_RUN}")
        print(f"SCAN_FULL_REPO (every scan): {SCAN_FULL_REPO}")
        if num_scans:
            print(f"Total scans to perform: {num_scans}")
        else:
            print("Running continuously...")
        print(f"{'='*80}\n")

        scans_performed = 0

        try:
            while True:
                self.perform_scan()
                scans_performed += 1

                if num_scans and scans_performed >= num_scans:
                    print("Completed all scheduled scans.")
                    break

                print(f"Next scan in {SCAN_INTERVAL} seconds...")
                print("Press Ctrl+C to stop\n")
                time.sleep(SCAN_INTERVAL)

        except KeyboardInterrupt:
            print("\n\nScanning stopped by user.")
            print(f"Total scans performed: {scans_performed}")


def main():
    """Main entry point"""
    # Check if source directory exists
    if not SOURCE_DIR.exists():
        print(f"\nSource directory not found: {SOURCE_DIR}")
        print("Please make sure you're running this from the project root directory.")
        return

    scanner = RepositoryScanner()

    # For testing: Run 3 scans with short interval
    # For production: Remove num_scans parameter to run continuously
    # scanner.run_periodic_scans()  # Runs forever
    scanner.run_periodic_scans(num_scans=3)  # Runs 3 times for testing


if __name__ == "__main__":
    main()
