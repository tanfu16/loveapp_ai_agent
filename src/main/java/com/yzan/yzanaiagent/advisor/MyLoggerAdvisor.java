package com.yzan.yzanaiagent.advisor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientMessageAggregator;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import reactor.core.publisher.Flux;

/**
 * 自定义日志 Advisor（Spring AI 1.1.2）
 * 打印 info 级别日志、只输出单次用户提示词和 AI 回复的文本
 *
 * 说明：
 * - 1.1.2 没有 CallAroundAdvisor/StreamAroundAdvisor/AdvisedRequest/AdvisedResponse
 * - 用 CallAdvisor/StreamAdvisor + ChatClientRequest/ChatClientResponse 等价替代
 * - 保留你原来想要的方法结构：getName/getOrder/before/observeAfter/aroundCall/aroundStream
 */
@Slf4j
public class MyLoggerAdvisor implements CallAdvisor, StreamAdvisor {

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public int getOrder() {
        return 0;
    }

    /** 等价于旧版 before(AdvisedRequest) */
    private ChatClientRequest before(ChatClientRequest request) {
        String userText = null;
        if (request != null && request.prompt() != null && request.prompt().getUserMessage() != null) {
            userText = request.prompt().getUserMessage().getText();
        }
        log.info("AI Request: {}", userText);
        return request;
    }

    /** 等价于旧版 observeAfter(AdvisedResponse) */
    private void observeAfter(ChatClientResponse response) {
        String text = null;
        if (response != null
                && response.chatResponse() != null
                && response.chatResponse().getResult() != null
                && response.chatResponse().getResult().getOutput() != null) {
            text = response.chatResponse().getResult().getOutput().getText();
        }
        log.info("AI Response: {}", text);
    }

    /** 等价于旧版 aroundCall(...) */
    public ChatClientResponse aroundCall(ChatClientRequest request, CallAdvisorChain chain) {
        request = this.before(request);
        ChatClientResponse resp = chain.nextCall(request);
        this.observeAfter(resp);
        return resp;
    }

    /** 等价于旧版 aroundStream(...) */
    public Flux<ChatClientResponse> aroundStream(ChatClientRequest request, StreamAdvisorChain chain) {
        request = this.before(request);
        Flux<ChatClientResponse> responses = chain.nextStream(request);

        // 等价于旧版 MessageAggregator.aggregateAdvisedResponse：聚合流式结果后回调 observeAfter
        return new ChatClientMessageAggregator()
                .aggregateChatClientResponse(responses, this::observeAfter);
    }

    // ====== 接口必须实现的方法（桥接到 aroundXxx，保证结构/语义一致）======

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
        return aroundCall(request, chain);
    }

    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest request, StreamAdvisorChain chain) {
        return aroundStream(request, chain);
    }
}
