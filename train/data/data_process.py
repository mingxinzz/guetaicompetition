import json

def transform_data(input_file, output_file):
    # 读取原始 train.json 数据（假设为列表形式）
    with open(input_file, 'r', encoding='utf-8') as f:
        data = json.load(f)
    
    new_data = []
    for idx, item in enumerate(data, start=1):
        # 合并 instruction 和 input 字段，若 input 不为空则添加空格分隔
        user_text = item.get("instruction", "")
        input_text = item.get("input", "")
        if input_text:
            user_text += " " + input_text
        
        # 构造新的会话格式
        new_item = {
            "conversations": [
                {"from": "user", "value": user_text.strip()},
                {"from": "assistant", "value": item.get("output", "")}
            ],
            "id": idx
        }
        new_data.append(new_item)
    
    # 将转换后的数据写入 output.json 文件中
    with open(output_file, 'w', encoding='utf-8') as f:
        json.dump(new_data, f, ensure_ascii=False, indent=2)

if __name__ == "__main__":
    # 输入文件 train.json，输出文件 output.json
    transform_data("merge.json", "train.json")
