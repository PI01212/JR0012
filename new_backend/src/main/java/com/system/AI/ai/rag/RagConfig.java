package com.system.AI.ai.rag;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.splitter.DocumentByParagraphSplitter;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * 加载 RAG
 */
@Configuration
public class RagConfig {

    private static final Logger log = LoggerFactory.getLogger(RagConfig.class);

    @Resource
    private EmbeddingModel qwenEmbeddingModel;

    @Resource
    private EmbeddingStore<TextSegment> embeddingStore;

    @Bean
    public ContentRetriever contentRetriever() {
        try {
            // ------ RAG ------
            // 1. 检查文档目录是否存在
            Path docsPath = Paths.get("src/main/resources/docs");
            if (!docsPath.toFile().exists()) {
                log.warn("RAG 文档目录不存在: {}", docsPath.toAbsolutePath());
                return createFallbackContentRetriever();
            }

            // 2. 加载文档
            List<Document> documents = FileSystemDocumentLoader.loadDocuments(docsPath);

            if (documents.isEmpty()) {
                log.warn("RAG 文档目录为空，跳过文档加载");
                return createFallbackContentRetriever();
            }

            log.info("加载了 {} 个文档进行 RAG 初始化", documents.size());

            // 3. 文档切割：将每个文档按每段进行分割，最大 1000 字符，每次重叠最多 200 个字符
            DocumentByParagraphSplitter paragraphSplitter = new DocumentByParagraphSplitter(1000, 200);

            // 4. 分批处理文档以避免批量大小限制
            int batchSize = 5; // 小批量处理，避免超过 25 的限制
            int totalProcessed = 0;

            for (int i = 0; i < documents.size(); i += batchSize) {
                int end = Math.min(i + batchSize, documents.size());
                List<Document> batch = documents.subList(i, end);

                // 为每个批次创建新的 ingestor
                EmbeddingStoreIngestor batchIngestor = EmbeddingStoreIngestor.builder()
                        .documentSplitter(paragraphSplitter)
                        // 为了提高搜索质量，为每个 TextSegment 添加文档名称
                        .textSegmentTransformer(textSegment -> {
                            String fileName = textSegment.metadata().getString("file_name");
                            if (fileName != null) {
                                return TextSegment.from(
                                        "文档: " + fileName + "\n内容: " + textSegment.text(),
                                        textSegment.metadata()
                                );
                            }
                            return textSegment;
                        })
                        // 使用指定的向量模型
                        .embeddingModel(qwenEmbeddingModel)
                        .embeddingStore(embeddingStore)
                        .build();

                // 处理当前批次
                batchIngestor.ingest(batch);
                totalProcessed += batch.size();
                log.info("已处理批次 {}/{}", totalProcessed, documents.size());

                // 添加延迟以避免速率限制
                if (i + batchSize < documents.size()) {
                    Thread.sleep(1000);
                }
            }

            log.info("RAG 初始化完成，共处理 {} 个文档", totalProcessed);

            // 5. 创建内容查询器
            return EmbeddingStoreContentRetriever.builder()
                    .embeddingStore(embeddingStore)
                    .embeddingModel(qwenEmbeddingModel)
                    .maxResults(5) // 最多 5 个检索结果
                    .minScore(0.75) // 过滤掉分数小于 0.75 的结果
                    .build();

        } catch (Exception e) {
            log.error("RAG 初始化失败，使用备用检索器: {}", e.getMessage(), e);
            return createFallbackContentRetriever();
        }
    }

    /**
     * 创建备用内容检索器
     */
    private ContentRetriever createFallbackContentRetriever() {
        log.warn("使用备用内容检索器");
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(qwenEmbeddingModel)
                .maxResults(3)
                .minScore(0.6)
                .build();
    }
}