package com.zl.AiCode.core;

import com.zl.AiCode.ai.AiCodeGeneratorService;
import com.zl.AiCode.ai.model.HtmlCodeResult;
import com.zl.AiCode.ai.model.MultiFileCodeResult;
import com.zl.AiCode.exception.BusinessException;
import com.zl.AiCode.exception.ErrorCode;
import com.zl.AiCode.model.enums.CodeGenTypeEnum;
import com.zl.AiCode.parser.CodeParserExecutor;
import com.zl.AiCode.saver.CodeFileSaverExecutor;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.io.File;

/**
 * AI 代码生成外观类，组合生成和保存功能
 */
@Service
@Slf4j
public class AiCodeGeneratorFacade {

    @Resource
    private AiCodeGeneratorService aiCodeGeneratorService;

    /**
     * 多文件生成时追加到用户消息末尾的强约束，避免模型只输出 HTML 而遗漏 CSS / JS
     */
    private static final String MULTI_FILE_OUTPUT_REMINDER =
            "\n\n请严格按 html、css、javascript 的顺序输出三个完整代码块，缺一不可，不要省略任何文件。";

    /**
     * 拼接多文件生成的用户消息
     */
    private String buildMultiFileMessage(String userMessage) {
        return userMessage + MULTI_FILE_OUTPUT_REMINDER;
    }

    /**
     * 统一入口：根据类型生成并保存代码（使用 appId）
     *
     * @param userMessage     用户提示词
     * @param codeGenTypeEnum 生成类型
     * @return 保存的目录
     */
    public File generateAndSaveCode(String userMessage, CodeGenTypeEnum codeGenTypeEnum, Long appId) {
        if (codeGenTypeEnum == null) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "生成类型为空");
        }
        return switch (codeGenTypeEnum) {
            case HTML -> {
                HtmlCodeResult result = aiCodeGeneratorService.generateHtmlCode(userMessage);
                yield CodeFileSaverExecutor.executeSaver(result, CodeGenTypeEnum.HTML, appId);
            }
            case MULTI_FILE -> {
                MultiFileCodeResult result = aiCodeGeneratorService.generateMultiFileCode(buildMultiFileMessage(userMessage));
                yield CodeFileSaverExecutor.executeSaver(result, CodeGenTypeEnum.MULTI_FILE, appId);
            }
            default -> {
                String errorMessage = "不支持的生成类型：" + codeGenTypeEnum.getValue();
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, errorMessage);
            }
        };
    }

    /**
     * 统一入口：根据类型生成并保存代码（流式，使用 appId）
     *
     * @param userMessage     用户提示词
     * @param codeGenTypeEnum 生成类型
     * @param appId           应用 ID
     */
    public Flux<String> generateAndSaveCodeStream(String userMessage, CodeGenTypeEnum codeGenTypeEnum, Long appId) {
        if (codeGenTypeEnum == null) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "生成类型为空");
        }
        return switch (codeGenTypeEnum) {
            case HTML -> {
                Flux<String> codeStream = aiCodeGeneratorService.generateHtmlCodeStream(userMessage);
                yield processCodeStream(codeStream, CodeGenTypeEnum.HTML, appId);
            }
            case MULTI_FILE -> {
                yield generateMultiFileCodeStream(userMessage, appId);
            }
            default -> {
                String errorMessage = "不支持的生成类型：" + codeGenTypeEnum.getValue();
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, errorMessage);
            }
        };
    }

    /**
     * 多文件模式分三步生成：HTML -> CSS -> JavaScript
     * 每次只要求模型输出一个代码块，避免一次性输出多个代码块时遗漏 CSS / JS
     */
    private Flux<String> generateMultiFileCodeStream(String userMessage, Long appId) {
        StringBuilder htmlBuilder = new StringBuilder();
        Flux<String> htmlStream = aiCodeGeneratorService.generateHtmlOnlyCodeStream(userMessage)
                .doOnNext(chunk -> htmlBuilder.append(chunk))
                .concatWithValues("\n\n");
        // HTML 生成完成后再请求 CSS，避免流式并发
        Flux<String> cssStream = Flux.defer(() ->
                aiCodeGeneratorService.generateCssCodeStream(buildStyleMessage(htmlBuilder.toString())))
                .concatWithValues("\n\n");
        Flux<String> jsStream = Flux.defer(() ->
                aiCodeGeneratorService.generateJsCodeStream(buildScriptMessage(htmlBuilder.toString())));
        return processCodeStream(Flux.concat(htmlStream, cssStream, jsStream), CodeGenTypeEnum.MULTI_FILE, appId);
    }

    private String buildStyleMessage(String htmlCode) {
        return "请根据下面的网页 HTML 代码编写完整的 style.css：\n\n" + htmlCode + "\n\n只输出一个 css 代码块。";
    }

    private String buildScriptMessage(String htmlCode) {
        return "请根据下面的网页 HTML 代码编写完整的 script.js：\n\n" + htmlCode + "\n\n只输出一个 javascript 代码块。";
    }

    /**
     * 通用流式代码处理方法（使用 appId）
     *
     * @param codeStream  代码流
     * @param codeGenType 代码生成类型
     * @param appId       应用 ID
     * @return 流式响应
     */
    private Flux<String> processCodeStream(Flux<String> codeStream, CodeGenTypeEnum codeGenType, Long appId) {
        StringBuilder codeBuilder = new StringBuilder();
        return codeStream.doOnNext(chunk -> {
            // 实时收集代码片段
            codeBuilder.append(chunk);
        }).doOnComplete(() -> {
            // 流式返回完成后保存代码
            try {
                String completeCode = codeBuilder.toString();
                // 使用执行器解析代码
                Object parsedResult = CodeParserExecutor.executeParser(completeCode, codeGenType);
                // 使用执行器保存代码
                File savedDir = CodeFileSaverExecutor.executeSaver(parsedResult, codeGenType, appId);
                log.info("保存成功，路径为：" + savedDir.getAbsolutePath());
            } catch (Exception e) {
                log.error("保存失败: {}", e.getMessage());
            }
        });
    }


}

