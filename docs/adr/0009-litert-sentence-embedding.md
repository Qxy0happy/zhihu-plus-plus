# 句向量推理改用 LiteRT 并按需下载模型

Android 的句向量推理由 ONNX Runtime 与 `model_O4.onnx` 改为 LiteRT 2.5.0（`litert` 与 `litert-gpu`）执行固定 512 序列的 fp16 权重 `.tflite` 模型。`SentenceEmbedding` 负责将 HFTokenizer 结果补齐或截断到 512，选择 GPU 并在不可用或初始化失败时回退 CPU；模型内置 mean pooling 与 L2 normalize，返回 768 维归一化向量。模型与 tokenizer 从固定 Hugging Face revision 下载并校验固定字节数与 SHA-256，模型托管在 `qxy0universe/text2vec-base-chinese-lite-rt`，tokenizer 沿用 `shibing624/text2vec-base-chinese` 的固定 revision。

## Considered Options

- 保留 ONNX Runtime 并把运行库拆为独立下载制品：保持既有推理与模型，但需要设计独立 runtime 制品的下载、校验、加载与更新约束；ONNX Runtime 的 arm64 原生库仍占宿主体积的主要部分。
- LiteRT CPU-only 搭配 dynamic int8 模型：APK 更小、模型约减半，但 GPU 无法加速，CPU 延迟与量化误差都高于 GPU + fp16 方案。
- LiteRT GPU 搭配 fp16 权重模型（采用）：移除 ONNX Runtime 原生库，模型体积与现网 `model_O4.onnx` 基本持平，支持设备上由 GPU 执行；GPU 不可用时回退 CPU。
- 同时打包 Qualcomm NPU（QAIRT）：需携带大型 QAIRT 运行库并绑定特定 HTP 架构，体积与维护成本不适合作为默认 APK 内容；GPU 路径已满足延迟需求。
- 使用 static int16、histogram int16 或 weight-only int4/int8 模型：在 CPU 回退延迟、GPU 支持或语义阈值稳定性上未达到要求。

## Consequences

- `sentence_embeddings` 不再依赖 ONNX Runtime；APK 原生库由 ONNX Runtime 变为 LiteRT，宿主发布包显著缩小。许可清单、应用 manifest 中的 ONNX 遥测移除声明与依赖文档同步更新。
- 模型为固定 512 序列，输入不再是可变长度；超长文本截断为前 511 个 token 加 `[SEP]`，短文本补零。mean pooling 与 L2 normalize 从 Kotlin 移入模型，`SentenceEmbedding` 只保留加载与编码接口。
- 模型下载需要新的固定 URL、大小与 SHA-256 校验；旧缓存 `model_O4.onnx` 在新模型加载成功后清理。
- ADR 0005 中“不更换端侧推理后端”的限制由本 ADR 取代；GPU 不可用时的 CPU 回退延迟高于 GPU 路径，但保留完整行为与可用的失败回退。
