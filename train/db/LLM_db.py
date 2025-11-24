from langchain.chains import LLMChain
from langchain.llms import HuggingFacePipeline
from langchain.prompts import PromptTemplate
from sklearn.metrics.pairwise import cosine_similarity
from transformers import AutoTokenizer, AutoModel
import torch
import mysql.connector
import numpy as np

# 初始化文本嵌入模型
model_name = "../model_hub/Qwen2ForCausalLM_14b"
tokenizer = AutoTokenizer.from_pretrained(model_name)
model = AutoModel.from_pretrained(model_name)

# 加载本地微调的 LLM（假设已微调并保存）
llm = HuggingFacePipeline.from_model_id(
    model_id=model_name,
    task="text-generation",
    device=0  # GPU加速
)

# 定义提示模板
prompt = PromptTemplate(
    input_variables=["query", "context"],
    template="""基于以下上下文，回答问题：
    
上下文：
{context}

问题：{query}
答案："""
)

# 构建问答链
qa_chain = LLMChain(llm=llm, prompt=prompt)

def get_embedding(text):
    inputs = tokenizer(text, return_tensors="pt", padding=True, truncation=True, max_length=128)
    with torch.no_grad():
        outputs = model(**inputs)
    return outputs.last_hidden_state.mean(dim=1).squeeze().numpy()

def search_similar_texts(query_text, top_k=3):
    # 生成查询向量
    query_embedding = get_embedding(query_text).reshape(1, -1)
    
    # 从数据库读取所有向量
    conn = mysql.connector.connect(
        host="localhost",
        user="root",
        password="Guet@4207",
        database="vector_db"
    )
    cursor = conn.cursor()
    cursor.execute("SELECT id, content, embedding FROM documents")
    rows = cursor.fetchall()
    
    # 解析数据
    ids, contents, embeddings = [], [], []
    for row in rows:
        ids.append(row[0])
        contents.append(row[1])
        embeddings.append(np.array(eval(row[2])))  # 将字符串解析为numpy数组
    
    # 计算相似度
    similarities = cosine_similarity(query_embedding, embeddings)[0]
    
    # 按相似度排序
    sorted_indices = np.argsort(similarities)[::-1][:top_k]
    
    # 返回结果
    results = []
    for idx in sorted_indices:
        results.append({
            "id": ids[idx],
            "content": contents[idx],
            "similarity": similarities[idx]
        })
    
    cursor.close()
    conn.close()
    return results

# 完整流程示例
def ask_question(user_query):
    # 1. 向量搜索获取相关上下文
    search_results = search_similar_texts(user_query)
    context = "\n".join([res["content"] for res in search_results])
    
    # 2. 调用 LLM 生成回答
    response = qa_chain.run({"query": user_query, "context": context})
    return response

# 示例问答
question = "你是那个名字叫ChatGPT的模型吗？"
answer = ask_question(question)
print(f"问题：{question}\n答案：{answer}")