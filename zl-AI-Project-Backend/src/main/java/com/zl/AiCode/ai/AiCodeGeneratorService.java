package com.zl.AiCode.ai;


import com.zl.AiCode.ai.model.HtmlCodeResult;
import com.zl.AiCode.ai.model.MultiFileCodeResult;
import dev.langchain4j.service.SystemMessage;
import reactor.core.publisher.Flux;

public interface AiCodeGeneratorService {

    /**
     * 生成 HTML 代码
     *
     * @param userMessage 用户消息
     * @return 生成的代码结果
     */
    @SystemMessage(fromResource = "prompt/codegen-html-system-prompt.txt")
    HtmlCodeResult generateHtmlCode(String userMessage);

    /**
     * 生成多文件代码
     *
     * @param userMessage 用户消息
     * @return 生成的代码结果
     */
    @SystemMessage(fromResource = "prompt/codegen-multi-file-system-prompt.txt")
    MultiFileCodeResult generateMultiFileCode(String userMessage);

    /**
     * 生成 HTML 代码（流式）
     *
     * @param userMessage 用户消息
     * @return 生成的代码结果
     */
    @SystemMessage(fromResource = "prompt/codegen-html-system-prompt.txt")
    Flux<String> generateHtmlCodeStream(String userMessage);

    /**
     * 生成多文件代码（流式）
     *
     * @param userMessage 用户消息
     * @return 生成的代码结果
     */
    @SystemMessage(fromResource = "prompt/codegen-multi-file-system-prompt.txt")
    Flux<String> generateMultiFileCodeStream(String userMessage);

    /**
     * 只生成 HTML 骨架（多文件模式第一阶段）
     *
     * @param userMessage 用户消息
     * @return 生成的 HTML 代码流
     */
    @SystemMessage(fromResource = "prompt/codegen-html-only-system-prompt.txt")
    Flux<String> generateHtmlOnlyCodeStream(String userMessage);

    /**
     * 根据 HTML 生成 CSS（多文件模式第二阶段）
     *
     * @param message 包含 HTML 代码的消息
     * @return 生成的 CSS 代码流
     */
    @SystemMessage(fromResource = "prompt/codegen-css-system-prompt.txt")
    Flux<String> generateCssCodeStream(String message);

    /**
     * 根据 HTML 生成 JavaScript（多文件模式第三阶段）
     *
     * @param message 包含 HTML 代码的消息
     * @return 生成的 JavaScript 代码流
     */
    @SystemMessage(fromResource = "prompt/codegen-js-system-prompt.txt")
    Flux<String> generateJsCodeStream(String message);

}
