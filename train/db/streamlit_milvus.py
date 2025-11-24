import streamlit as st
from langchain_community.document_loaders import DirectoryLoader, PyPDFLoader
from langchain.text_splitter import RecursiveCharacterTextSplitter
from transformers import AutoTokenizer, AutoModel, AutoModelForCausalLM, pipeline
from langchain_community.llms import HuggingFacePipeline
import torch
import numpy as np
import os
import hashlib
from pymilvus import (
    connections,
    FieldSchema, CollectionSchema, DataType,
    Collection, utility
)
from langchain_core.runnables import RunnableSequence
from langchain.prompts import PromptTemplate

# ================= 配置参数 =================
EMBED_MODEL = "../model_hub/BAAI/bge-large-zh-v1___5"
GEN_MODEL = "../model_hub/Tower-Babel/Babel-9B-Chat"
MILVUS_HOST = "localhost"
MILVUS_PORT = "19530"
COLLECTION_NAME = "doc_vectors"
DIMENSION = 1024
BATCH_SIZE = 64
DOCS_DIR = "./docs"
MAX_CONTEXT_LENGTH = 4096

# ============== 初始化模型 ==============
@st.cache_resource
def load_models():
    # 嵌入模型
    emb_tokenizer = AutoTokenizer.from_pretrained(EMBED_MODEL)
    emb_model = AutoModel.from_pretrained(EMBED_MODEL)
    
    # 生成模型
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
    
    # 文本生成管道
    text_generation_pipeline = pipeline(
        "text-generation",
        model=gen_model,
        tokenizer=gen_tokenizer,
        max_new_tokens=256,
        temperature=0.3,
        top_p=0.9,
        do_sample=True,
        device_map="auto"
    )
    
    return emb_tokenizer, emb_model, HuggingFacePipeline(pipeline=text_generation_pipeline)

# ============== 向量数据库初始化 ==============
def init_milvus():
    try:
        connections.connect(host=MILVUS_HOST, port=MILVUS_PORT)
        if not utility.has_collection(COLLECTION_NAME):
            st.info("正在创建新的向量数据库集合...")
            fields = [
                FieldSchema(name="id", dtype=DataType.INT64, is_primary=True, auto_id=True),
                FieldSchema(name="file_hash", dtype=DataType.VARCHAR, max_length=64),
                FieldSchema(name="content", dtype=DataType.VARCHAR, max_length=4096),
                FieldSchema(name="vector", dtype=DataType.FLOAT_VECTOR, dim=DIMENSION)
            ]
            schema = CollectionSchema(fields, description="Document vectors")
            collection = Collection(COLLECTION_NAME, schema)
            index_params = {
                "index_type": "IVF_FLAT",
                "metric_type": "IP",
                "params": {"nlist": 256}
            }
            collection.create_index("vector", index_params)
            collection.load()
            st.success("集合创建完成")
        else:
            collection = Collection(COLLECTION_NAME)
            collection.load()
            st.info("使用现有集合")
            
        return collection
    
    except Exception as e:
        st.error(f"数据库连接失败: {str(e)}")
        return None

# ============== 文档处理 ==============
def get_file_hash(content):
    return hashlib.md5(content).hexdigest()

def process_uploaded_files(uploaded_files):
    # 如果文件已处理则不重复处理
    if st.session_state.get("files_processed", False):
        st.info("文档已处理，无需重复上传")
        return

    if not os.path.exists(DOCS_DIR):
        os.makedirs(DOCS_DIR)
    
    for file in uploaded_files:
        file_path = os.path.join(DOCS_DIR, file.name)
        with open(file_path, "wb") as f:
            f.write(file.getbuffer())
    
    process_documents()
    st.session_state["files_processed"] = True  # 标记文件已处理

def process_documents():
    try:
        collection = init_milvus()
        if collection is None:
            st.error("无法连接到向量数据库")
            return
        loader = DirectoryLoader(
            DOCS_DIR,
            glob="**/*.pdf",
            loader_cls=PyPDFLoader,
            use_multithreading=True
        )
        documents = loader.load()
        
        text_splitter = RecursiveCharacterTextSplitter(
            chunk_size=512,
            chunk_overlap=64,
            length_function=lambda x: len(st.session_state.emb_tokenizer.encode(x))
        )
        chunks = text_splitter.split_documents(documents)
        
        collection = init_milvus()
        
        batch_data = []
        for chunk in chunks:
            try:
                with open(chunk.metadata['source'], "rb") as f:
                    file_content = f.read()
                file_hash = get_file_hash(file_content)
                content = chunk.page_content.encode('ascii', 'ignore').decode('ascii')
                
                with torch.no_grad():
                    vector = get_embedding(content)
                
                normalized_vector = normalize_vector(vector)
                
                batch_data.append({
                    "file_hash": file_hash,
                    "content": content,
                    "vector": normalized_vector
                })
                
                if len(batch_data) >= BATCH_SIZE:
                    insert_batch(collection, batch_data)
                    batch_data.clear()
                    
            except Exception as e:
                st.error(f"处理文档时出错：{str(e)}")
                continue

        if batch_data:
            try:
                insert_batch(collection, batch_data)
            except Exception as e:
                st.error(f"批量插入失败: {str(e)}")
                collection.load()
                insert_batch(collection, batch_data)
    
    except Exception as e:
        st.error(f"文档处理流程错误: {str(e)}")

# ============== 工具函数 ==============
def normalize_vector(vector):
    norm = np.linalg.norm(vector)
    return vector / norm if norm != 0 else vector

def get_embedding(text):
    inputs = st.session_state.emb_tokenizer(
        [text], 
        padding=True, 
        truncation=True, 
        max_length=512,
        return_tensors="pt"
    )
    
    with torch.no_grad():
        outputs = st.session_state.emb_model(**inputs)
    
    return outputs.last_hidden_state.mean(dim=1).squeeze().numpy()

def insert_batch(collection, batch_data):
    if not collection or not batch_data:
        raise ValueError("无效的集合或数据")
    
    try:
        contents = [str(item["content"])[:4095] for item in batch_data]
        hashes = [str(item["file_hash"])[:63] for item in batch_data]
        vectors = [item["vector"].astype(np.float32).tolist() for item in batch_data]
        
        collection.insert([hashes, contents, vectors])
        st.success(f"成功插入 {len(batch_data)} 条数据")
        
    except Exception as e:
        st.error(f"数据插入失败: {str(e)}")
        collection.load()
        collection.insert([hashes, contents, vectors])

# ============== 问答系统 ==============
prompt = PromptTemplate(
    input_variables=["query", "context"],
    template="""基于以下上下文用中文简洁回答，不知道请说明：

上下文：{context}

问题：{query}
答案："""
)

def semantic_search(query, top_k=2):
    query_vector = get_embedding(query)
    normalized_query = normalize_vector(query_vector).reshape(1, -1).tolist()
    
    collection = Collection(COLLECTION_NAME)
    collection.load()
    search_params = {"metric_type": "IP", "params": {"nprobe": 10}}
    
    results = collection.search(
        data=normalized_query,
        anns_field="vector",
        param=search_params,
        limit=top_k,
        output_fields=["content"]
    )
    
    return [{"content": hit.entity.get("content"), "score": hit.score} for hit in results[0]]

def generate_answer(query):
    search_results = semantic_search(query)
    context = "\n".join([res["content"] for res in search_results])
    
    qa_chain = RunnableSequence(prompt | st.session_state.llm)
    return qa_chain.invoke({"query": query, "context": context[:2000]})

# ============== Streamlit界面 ==============
def main():
    st.title("智能文档问答系统")
    
    if "emb_tokenizer" not in st.session_state:
        emb_tokenizer, emb_model, llm = load_models()
        st.session_state.update({
            "emb_tokenizer": emb_tokenizer,
            "emb_model": emb_model,
            "llm": llm
        })
    
    with st.sidebar:
        st.header("文档管理")
        uploaded_files = st.file_uploader(
            "上传PDF文档", 
            type="pdf",
            accept_multiple_files=True
        )
        if uploaded_files:
            with st.spinner("正在处理文档..."):
                process_uploaded_files(uploaded_files)
    
    st.header("文档问答")
    query = st.text_input("请输入您的问题：", placeholder="在此输入问题...")
    
    if query:
        with st.spinner("正在思考..."):
            try:
                answer = generate_answer(query)
                st.markdown(f"**答案：**\n\n{answer}")
            except Exception as e:
                st.error(f"生成答案时出错：{str(e)}")

if __name__ == "__main__":
    main()
