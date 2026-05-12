# 智能客服 Agent 服务

基于 FastAPI + DeepSeek Chat API 的智能客服服务，集成 RAG（检索增强生成）能力，使用 Chroma 向量数据库存储知识文档。

## 1. 安装依赖

```bash
cd agent
pip install -r requirements.txt
```

首次安装 `sentence-transformers` 会同时下载 PyTorch 等依赖，体积较大。

## 2. 配置环境变量

```bash
copy .env.example .env
```

编辑 `.env` 文件，填写必要配置：

```text
DEEPSEEK_API_KEY=你的 DeepSeek API Key
```

### 全部环境变量说明

| 变量名 | 必填 | 默认值 | 说明 |
|--------|------|--------|------|
| `DEEPSEEK_API_KEY` | 是 | — | DeepSeek API 密钥 |
| `DEEPSEEK_MODEL` | 否 | `deepseek-chat` | 调用的模型名称 |
| `RAG_ENABLED` | 否 | `true` | 是否启用 RAG 检索；设为 `false` / `0` / `no` 可关闭 |
| `RAG_EMBEDDING_MODEL` | 否 | `paraphrase-multilingual-MiniLM-L12-v2` | sentence-transformers 嵌入模型名 |
| `RAG_CHROMA_DIR` | 否 | `./chroma_db` | Chroma 持久化数据目录 |
| `RAG_COLLECTION_NAME` | 否 | `office_knowledge` | Chroma collection 名称 |
| `RAG_TOP_K` | 否 | `5` | 每次检索返回的最相关文档片段数 |

> 不要把 `.env` 或真实 API Key 提交到版本控制中。

## 3. 初始化知识库

将 `knowledge/docs/` 下的 `.md` / `.txt` 知识文件切分并写入 Chroma 向量数据库：

```bash
cd agent
python -m rag.ingest
```

输出示例：

```
  [ingest] office_system_knowledge.md: 22 chunks
[ingest] Done. Files: 1, Total chunks: 22
```

- 首次运行会自动下载 embedding 模型（约 500 MB），后续自动使用本地缓存。
- 重复运行使用 `upsert`，不会产生重复数据。
- 如需新增知识，在 `knowledge/docs/` 下添加 `.md` 或 `.txt` 文件后重新运行即可。

### Chroma 数据目录

默认存储在 `agent/chroma_db/`（相对于运行目录）。该目录已在 `.gitignore` 中排除，不会被提交。可通过 `RAG_CHROMA_DIR` 环境变量更改位置。

## 4. 启动服务

```bash
cd agent
uvicorn app:app --host 127.0.0.1 --port 8000
```

## 5. 接口

### GET /health

健康检查。

```bash
curl http://127.0.0.1:8000/health
```

返回：`{"status":"ok"}`

### POST /chat

智能客服对话。当 RAG 启用时，会自动检索知识库上下文注入 LLM prompt。

请求体：

```json
{
  "userId": 1,
  "username": "staff1",
  "role": "STAFF",
  "message": "我怎么申请办公用品？"
}
```

响应体：

```json
{
  "reply": "..."
}
```

请求/响应格式与 Java 后端 `AgentChatRequest` / `AgentChatResponse` 完全一致，Java 后端无需修改。

## 6. 关闭 RAG

如果不需要 RAG 能力（例如 Chroma 尚未初始化），可在 `.env` 中设置：

```text
RAG_ENABLED=false
```

此时 Agent 会退回到纯 LLM 模式，仍可正常提供客服问答。

## 7. 目录结构

```
agent/
├── app.py                  # FastAPI 主应用
├── prompts.py              # System prompt 和 prompt 构建
├── requirements.txt        # Python 依赖
├── .env.example            # 环境变量模板
├── rag/
│   ├── __init__.py
│   ├── embeddings.py       # sentence-transformers 嵌入函数
│   ├── chroma_store.py     # Chroma 客户端和 collection
│   ├── retriever.py        # 向量检索
│   └── ingest.py           # 知识文件入库脚本
├── knowledge/
│   └── docs/               # 知识文档（.md / .txt）
│       └── office_system_knowledge.md
└── chroma_db/              # Chroma 持久化数据（自动生成，已 gitignore）
```
