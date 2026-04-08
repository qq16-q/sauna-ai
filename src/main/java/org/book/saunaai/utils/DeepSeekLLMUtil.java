package org.book.saunaai.utils;

import org.book.saunaai.config.AiConfig;
import okhttp3.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class DeepSeekLLMUtil {
    private static final Logger logger = LoggerFactory.getLogger(DeepSeekLLMUtil.class);

    @Autowired
    private AiConfig aiConfig;

    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(80, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build();

    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    // 定义请求数据结构
    public static class ChatRequest {
        private String model;
        private List<Message> messages;
        private double temperature;
        private int max_tokens;
        private List<Tool> tools;
        private String tool_choice;

        public ChatRequest(String model, List<Message> messages, double temperature, int max_tokens) {
            this.model = model;
            this.messages = messages;
            this.temperature = temperature;
            this.max_tokens = max_tokens;
        }

        public ChatRequest(String model, List<Message> messages, double temperature, int max_tokens, List<Tool> tools, String tool_choice) {
            this.model = model;
            this.messages = messages;
            this.temperature = temperature;
            this.max_tokens = max_tokens;
            this.tools = tools;
            this.tool_choice = tool_choice;
        }

        // getters and setters
        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }
        public List<Message> getMessages() { return messages; }
        public void setMessages(List<Message> messages) { this.messages = messages; }
        public double getTemperature() { return temperature; }
        public void setTemperature(double temperature) { this.temperature = temperature; }
        public int getMax_tokens() { return max_tokens; }
        public void setMax_tokens(int max_tokens) { this.max_tokens = max_tokens; }
        public List<Tool> getTools() { return tools; }
        public void setTools(List<Tool> tools) { this.tools = tools; }
        public String getTool_choice() { return tool_choice; }
        public void setTool_choice(String tool_choice) { this.tool_choice = tool_choice; }
    }

    public static class Message {
        private String role;
        private String content;
        private List<ToolCall> tool_calls;

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }

        // getters and setters
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public List<ToolCall> getTool_calls() { return tool_calls; }
        public void setTool_calls(List<ToolCall> tool_calls) { this.tool_calls = tool_calls; }
    }

    public static class Tool {
        private String type;
        private Function function;

        public Tool(String type, Function function) {
            this.type = type;
            this.function = function;
        }

        // getters and setters
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public Function getFunction() { return function; }
        public void setFunction(Function function) { this.function = function; }
    }

    public static class Function {
        private String name;
        private String description;
        private Object parameters;

        public Function(String name, String description, Object parameters) {
            this.name = name;
            this.description = description;
            this.parameters = parameters;
        }

        // getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Object getParameters() { return parameters; }
        public void setParameters(Object parameters) { this.parameters = parameters; }
    }

    public static class ToolCall {
        private String id;
        private String type;
        private Function function;

        // getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public Function getFunction() { return function; }
        public void setFunction(Function function) { this.function = function; }
    }

    public static class ChatResponse {
        private Choice[] choices;
        private Usage usage;

        public static class Choice {
            private Message message;
            private String finish_reason;

            public Message getMessage() { return message; }
            public void setMessage(Message message) { this.message = message; }
            public String getFinish_reason() { return finish_reason; }
            public void setFinish_reason(String finish_reason) { this.finish_reason = finish_reason; }
        }

        public static class Usage {
            private int prompt_tokens;
            private int completion_tokens;
            private int total_tokens;

            // getters and setters
            public int getPrompt_tokens() { return prompt_tokens; }
            public void setPrompt_tokens(int prompt_tokens) { this.prompt_tokens = prompt_tokens; }
            public int getCompletion_tokens() { return completion_tokens; }
            public void setCompletion_tokens(int completion_tokens) { this.completion_tokens = completion_tokens; }
            public int getTotal_tokens() { return total_tokens; }
            public void setTotal_tokens(int total_tokens) { this.total_tokens = total_tokens; }
        }

        public Choice[] getChoices() { return choices; }
        public void setChoices(Choice[] choices) { this.choices = choices; }
        public Usage getUsage() { return usage; }
        public void setUsage(Usage usage) { this.usage = usage; }
    }

    /**
     * 普通聊天，不使用 Function Calling
     */
    public String chat(String userMessage) throws IOException {
        List<Message> messages = new ArrayList<>();
        messages.add(new Message("user", userMessage));

        return chat(messages);
    }

    /**
     * 多轮对话聊天
     */
    public String chat(List<Message> messages) throws IOException {
        ChatRequest requestData = new ChatRequest(
                aiConfig.getModel(),
                messages,
                aiConfig.getTemperature(),
                aiConfig.getMaxTokens()
        );

        return executeRequest(requestData);
    }

    /**
     * 使用 Function Calling 的聊天
     */
    public ChatResponse chatWithFunctionCalling(List<Message> messages, List<Tool> tools) throws IOException {
        ChatRequest requestData = new ChatRequest(
                aiConfig.getModel(),
                messages,
                aiConfig.getTemperature(),
                aiConfig.getMaxTokens(),
                tools,
                "auto"
        );

        return executeRequestWithResponse(requestData);
    }

    /**
     * 执行请求并返回文本内容
     */
    private String executeRequest(ChatRequest requestData) throws IOException {
        ChatResponse response = executeRequestWithResponse(requestData);
        if (response.getChoices() != null && response.getChoices().length > 0) {
            return response.getChoices()[0].getMessage().getContent();
        }
        return "抱歉，我无法处理您的请求。";
    }

    /**
     * 执行请求并返回完整响应
     */
    private ChatResponse executeRequestWithResponse(ChatRequest requestData) throws IOException {
        Headers headers = new Headers.Builder()
                .add("Authorization", "Bearer " + aiConfig.getApiKey())
                .add("Content-Type", "application/json")
                .build();

        String jsonBody = gson.toJson(requestData);
        logger.debug("DeepSeek API 请求: {}", jsonBody);

        RequestBody body = RequestBody.create(jsonBody, MediaType.parse("application/json"));
        Request request = new Request.Builder()
                .url(aiConfig.getApiUrl())
                .headers(headers)
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                String responseBody = response.body().string();
                logger.debug("DeepSeek API 响应: {}", responseBody);
                return gson.fromJson(responseBody, ChatResponse.class);
            } else {
                String errorBody = response.body() != null ? response.body().string() : "Unknown error";
                logger.error("DeepSeek API 请求失败: {} - {}", response.code(), errorBody);
                throw new IOException("DeepSeek API 请求失败: " + response.code() + " - " + errorBody);
            }
        }
    }

    /**
     * 创建会员管理相关的 Function Tools
     */
    public static List<Tool> createMemberTools() {
        List<Tool> tools = new ArrayList<>();

        // 新增会员工具
        tools.add(new Tool("function", new Function(
                "addMember",
                "新增会员到系统中",
                new Object() {
                    public String type = "object";
                    public Object properties = new Object() {
                        public Object name = new Object() {
                            public String type = "string";
                            public String description = "会员姓名";
                        };
                        public Object phone = new Object() {
                            public String type = "string";
                            public String description = "手机号，11位数字";
                        };
                        public Object level = new Object() {
                            public String type = "string";
                            public String description = "会员等级：普通、黄金、钻石";
                            public String[] enumValues = {"普通", "黄金", "钻石"};
                        };
                        public Object expire = new Object() {
                            public String type = "string";
                            public String description = "到期时间，格式：YYYY-MM-DD";
                        };
                    };
                    public String[] required = {"name", "phone", "level", "expire"};
                }
        )));

        // 查询会员工具
        tools.add(new Tool("function", new Function(
                "getMember",
                "根据ID查询会员信息",
                new Object() {
                    public String type = "object";
                    public Object properties = new Object() {
                        public Object id = new Object() {
                            public String type = "integer";
                            public String description = "会员ID";
                        };
                    };
                    public String[] required = {"id"};
                }
        )));

        // 更新会员工具
        tools.add(new Tool("function", new Function(
                "updateMember",
                "更新会员信息",
                new Object() {
                    public String type = "object";
                    public Object properties = new Object() {
                        public Object id = new Object() {
                            public String type = "integer";
                            public String description = "会员ID";
                        };
                        public Object name = new Object() {
                            public String type = "string";
                            public String description = "会员姓名";
                        };
                        public Object phone = new Object() {
                            public String type = "string";
                            public String description = "手机号，11位数字";
                        };
                        public Object level = new Object() {
                            public String type = "string";
                            public String description = "会员等级：普通、黄金、钻石";
                        };
                        public Object expire = new Object() {
                            public String type = "string";
                            public String description = "到期时间，格式：YYYY-MM-DD";
                        };
                    };
                    public String[] required = {"id", "name", "phone", "level", "expire"};
                }
        )));

        // 删除会员工具
        tools.add(new Tool("function", new Function(
                "deleteMember",
                "删除会员",
                new Object() {
                    public String type = "object";
                    public Object properties = new Object() {
                        public Object id = new Object() {
                            public String type = "integer";
                            public String description = "会员ID";
                        };
                    };
                    public String[] required = {"id"};
                }
        )));

        // 查询所有会员工具
        tools.add(new Tool("function", new Function(
                "listMembers",
                "查询所有会员列表",
                new Object() {
                    public String type = "object";
                    public Object properties = new Object() {};
                    public String[] required = {};
                }
        )));

        return tools;
    }
}