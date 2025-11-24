import json
import argparse
from pathlib import Path

def merge_json_files(input_files, output_dir):
    merged_data = []
    
    for file in input_files:
        try:
            with open(file, 'r', encoding='utf-8') as f:
                data = json.load(f)
                if isinstance(data, list):
                    merged_data.extend(data)
                else:
                    merged_data.append(data)
        except Exception as e:
            print(f"Error processing {file}: {e}")
    
    output_dir = Path(output_dir)
    output_dir.mkdir(parents=True, exist_ok=True)
    output_file = output_dir / "merged.json"
    
    with open(output_file, 'w', encoding='utf-8') as f:
        json.dump(merged_data, f, ensure_ascii=False, indent=4)
    
    print(f"Merged JSON saved to {output_file}")

if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Merge multiple JSON files into one.")
    parser.add_argument("input_files", nargs='+', help="List of input JSON files")
    parser.add_argument("--output-dir", required=True, help="Output directory to save merged JSON")
    
    args = parser.parse_args()
    merge_json_files(args.input_files, args.output_dir)