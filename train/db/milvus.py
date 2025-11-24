from langchain_community.document_loaders import DirectoryLoader, PyPDFLoader
from langchain.text_splitter import RecursiveCharacterTextSplitter
from transformers import AutoTokenizer, AutoModel, AutoModelForCausalLM, pipeline, BitsAndBytesConfig
from langchain_community.llms import HuggingFacePipeline
import torch
import numpy as np
import os
import gc
from datetime import datetime
from pymilvus import (
    connections,
    FieldSchema, CollectionSchema, DataType,
    Collection, utility
)
from langchain_core.runnables import RunnableSequence
from langchain.prompts import PromptTemplate
from langchain.chains import LLMChain
from sklearn.metrics.pairwise import cosine_similarity

# ================= 配置参数 =================
EMBED_MODEL = "../model_hub/BAAI/bge-large-zh-v1___5"      # 更高效的嵌入模型
GEN_MODEL = "../model_hub/Tower-Babel/Babel-9B-Chat"
MILVUS_HOST = "localhost"
MILVUS_PORT = "19530"
COLLECTION_NAME = "doc_vectors"
DIMENSION = 1024                           # 适配bge模型维度
BATCH_SIZE = 64                            # 减小批处理大小
DOCS_DIR = "./docs"
MAX_CONTEXT_LENGTH = 4096

# ================ 量化配置 ================
# quantization_config = BitsAndBytesConfig(
#     load_in_4bit=True,
#     bnb_4bit_compute_dtype=torch.float16,
#     bnb_4bit_quant_type="nf4",
#     bnb_4bit_use_double_quant=True,
# )

# ================ Milvus 初始化 ================
connections.connect(host=MILVUS_HOST, port=MILVUS_PORT)

# 定义集合结构（适配新维度）
fields = [
    FieldSchema(name="id", dtype=DataType.INT64, is_primary=True, auto_id=True),
    FieldSchema(name="file_hash", dtype=DataType.VARCHAR, max_length=64),
    FieldSchema(name="content", dtype=DataType.VARCHAR, max_length=4096),
    FieldSchema(name="vector", dtype=DataType.FLOAT_VECTOR, dim=DIMENSION)
]

schema = CollectionSchema(fields, description="Document vectors")
if utility.has_collection(COLLECTION_NAME):
    utility.drop_collection(COLLECTION_NAME)

collection = Collection(COLLECTION_NAME, schema)

# 创建索引
index_params = {
    "index_type": "IVF_FLAT",
    "metric_type": "IP",
    "params": {"nlist": 256}
}
collection.create_index("vector", index_params)
collection.load()

# ============== 模型初始化 ==============
# 嵌入模型（CPU处理）
emb_tokenizer = AutoTokenizer.from_pretrained(EMBED_MODEL)
emb_model = AutoModel.from_pretrained(EMBED_MODEL)

# 生成模型（4bit量化）
gen_tokenizer = AutoTokenizer.from_pretrained(
    GEN_MODEL,
    use_fast=False,
    trust_remote_code=True
)
gen_model = AutoModelForCausalLM.from_pretrained(
    GEN_MODEL,
    device_map="auto",
    trust_remote_code=True
)

text_generation_pipeline = pipeline(
    "text-generation",
    model=gen_model,
    tokenizer=gen_tokenizer,
    max_new_tokens=256,
    temperature=0.3,
    top_p=0.9,
    do_sample=True,  # 启用采样
    device_map="auto"
)

llm = HuggingFacePipeline(pipeline=text_generation_pipeline)

# ============== 文档处理优化 ==============
def get_file_hash(file_path):
    return str(os.path.getmtime(file_path))

def process_documents():
    loader = DirectoryLoader(
        DOCS_DIR,
        glob="**/*.pdf",
        loader_cls=PyPDFLoader,
        show_progress=True,
        use_multithreading=True
    )
    documents = loader.load()
    
    text_splitter = RecursiveCharacterTextSplitter(
        chunk_size=512,  # 减小分块大小
        chunk_overlap=64,
        length_function=lambda x: len(emb_tokenizer.encode(x))
    )
    chunks = text_splitter.split_documents(documents)
    
    batch_data = []
    
    for chunk in chunks:
        try:
            file_hash = get_file_hash(chunk.metadata['source'])
            content = chunk.page_content.encode('ascii', 'ignore').decode('ascii')
            
            # 使用CPU生成嵌入
            with torch.no_grad():
                vector = get_embedding(content)
            
            normalized_vector = normalize_vector(vector)
            
            batch_data.append({
                "file_hash": file_hash,
                "content": content,
                "vector": normalized_vector
            })
            
            if len(batch_data) >= BATCH_SIZE:
                insert_batch(batch_data)
                batch_data.clear()
                gc.collect()
                
        except Exception as e:
            print(f"处理文档时出错：{str(e)}")
            continue
    
    if batch_data:
        insert_batch(batch_data)

def insert_batch(batch_data):
    contents = [item["content"] for item in batch_data]
    hashes = [item["file_hash"] for item in batch_data]
    vectors = [item["vector"] for item in batch_data]
    
    collection.insert([hashes, contents, vectors])
    print(f"插入 {len(batch_data)} 条数据")
    torch.cuda.empty_cache()

# ============== 向量处理优化 ==============
def normalize_vector(vector):
    norm = np.linalg.norm(vector)
    return vector / norm if norm != 0 else vector

def get_embedding(text):
    inputs = emb_tokenizer(
        [text], 
        padding=True, 
        truncation=True, 
        max_length=512,
        return_tensors="pt"
    )
    
    with torch.no_grad():
        outputs = emb_model(**inputs)
    
    # 使用均值池化
    embeddings = outputs.last_hidden_state.mean(dim=1).squeeze().numpy()
    
    del inputs, outputs
    gc.collect()
    
    return embeddings

# ============== 问答系统优化 ==============
prompt = PromptTemplate(
    input_variables=["query", "context"],
    template="""基于以下上下文用中文简洁回答，不知道请说明：

上下文：{context}

问题：{query}
答案："""
)

qa_chain = RunnableSequence(prompt | llm)

def semantic_search(query, top_k=2):  # 减少返回结果数量
    query_vector = get_embedding(query)
    normalized_query = normalize_vector(query_vector).reshape(1, -1).tolist()
    
    search_params = {"metric_type": "IP", "params": {"nprobe": 10}}
    
    results = collection.search(
        data=normalized_query,
        anns_field="vector",
        param=search_params,
        limit=top_k,
        output_fields=["content"]
    )
    
    return [{"content": hit.entity.get("content"), "score": hit.score} for hit in results[0]]

def generate_answer(query, context):
    try:
        return qa_chain.invoke({"query": query, "context": context})
    except Exception as e:
        print(f"生成错误：{str(e)}")
        torch.cuda.empty_cache()
        return "答案生成失败，请尝试简化问题"

def ask_question(query):
    search_results = semantic_search(query)
    context = "\n".join([res["content"] for res in search_results])
    return generate_answer(query, context[:2000])  # 限制上下文长度

# ============== 终端交互优化 ==============
def terminal_chat():
    print("文档问答系统（输入exit退出）\n-------------------------")
    
    if not os.path.exists(DOCS_DIR):
        os.makedirs(DOCS_DIR)
    
    # 初始文档处理（使用CPU）
    with torch.no_grad():
        process_documents()
    
    while True:
        try:
            query = input("\n问题：").strip()
            if query.lower() in ["exit", "quit"]: break
            if not query: continue
            
            # 释放嵌入模型内存
            torch.cuda.empty_cache()
            
            print("思考中...", end='\r')
            answer = ask_question(query)
            print(f"\n答案：{answer}")
            
        except Exception as e:
            print(f"错误：{str(e)}")
            torch.cuda.empty_cache()

if __name__ == "__main__":
    terminal_chat()

