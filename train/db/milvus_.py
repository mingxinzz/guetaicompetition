from pymilvus import connections

try:
    connections.connect(host="localhost", port="19530")
    print("✅ Milvus 连接成功")
except Exception as e:
    print(f"❌ 连接失败: {str(e)}")
