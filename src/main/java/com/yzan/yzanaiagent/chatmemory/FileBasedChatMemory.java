package com.yzan.yzanaiagent.chatmemory;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import org.objenesis.strategy.StdInstantiatorStrategy;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 基于文件持久化的对话记忆（适配 ChatMemory: add/get/clear）
 *
 * 行为（方案 A）：
 * - get(conversationId) 只返回最近 windowSize 条
 * - add(...) 写入后也会裁剪，只保留最近 windowSize 条（防止文件无限增大）
 *
 * 如果你希望“存全量但取最近 N 条”：
 * - 把 add(...) 里的裁剪逻辑删掉即可
 */
public class FileBasedChatMemory implements ChatMemory {

    private final String baseDir;
    private final int windowSize; // 最近 N 条（建议 10~50）
    private static final Kryo kryo = new Kryo();

    static {
        kryo.setRegistrationRequired(false);
        // 如果你遇到 Kryo 无法实例化某些类，再保留这一行；一般也能工作
        kryo.setInstantiatorStrategy(new StdInstantiatorStrategy());
    }

    public FileBasedChatMemory(String dir) {
        this(dir, 20);
    }

    public FileBasedChatMemory(String dir, int windowSize) {
        this.baseDir = dir;
        this.windowSize = Math.max(0, windowSize);

        File d = new File(dir);
        if (!d.exists()) {
            //noinspection ResultOfMethodCallIgnored
            d.mkdirs();
        }
    }

    @Override
    public void add(String conversationId, List<Message> messages) {
        if (conversationId == null || conversationId.isBlank() || messages == null || messages.isEmpty()) {
            return;
        }

        List<Message> all = readAll(conversationId);
        all.addAll(messages);

        // ✅ 存也裁剪：只保留最近 windowSize 条（防止文件无限增长）
        if (windowSize > 0 && all.size() > windowSize) {
            all = new ArrayList<>(all.subList(all.size() - windowSize, all.size()));
        }

        writeAll(conversationId, all);
    }

    @Override
    public List<Message> get(String conversationId) {
        if (conversationId == null || conversationId.isBlank()) {
            return Collections.emptyList();
        }

        List<Message> all = readAll(conversationId);

        // ✅ 取也裁剪：只返回最近 windowSize 条
        if (windowSize > 0 && all.size() > windowSize) {
            return all.subList(all.size() - windowSize, all.size());
        }
        return all;
    }

    @Override
    public void clear(String conversationId) {
        if (conversationId == null || conversationId.isBlank()) return;
        File file = getConversationFile(conversationId);
        if (file.exists()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    // ----------------- file io -----------------

    @SuppressWarnings("unchecked")
    private List<Message> readAll(String conversationId) {
        File file = getConversationFile(conversationId);
        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (Input input = new Input(new FileInputStream(file))) {
            Object obj = kryo.readClassAndObject(input);
            if (obj instanceof List<?>) {
                return (List<Message>) obj;
            }
            return new ArrayList<>();
        } catch (Exception e) {
            // 读坏了就当没有，避免影响主流程
            return new ArrayList<>();
        }
    }

    private void writeAll(String conversationId, List<Message> messages) {
        File file = getConversationFile(conversationId);
        try (Output output = new Output(new FileOutputStream(file))) {
            kryo.writeClassAndObject(output, messages);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private File getConversationFile(String conversationId) {
        // 简单清洗，避免 Windows 文件名非法字符
        String safe = conversationId.replaceAll("[^a-zA-Z0-9._-]", "_");
        return new File(baseDir, safe + ".kryo");
    }
}
