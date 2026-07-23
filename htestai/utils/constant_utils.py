# 默认配置
DEFAULT_LLM_TYPE = "openai"
DEFAULT_TEMPERATURE = 0.7

# 模型配置字典
MODEL_CONFIGS = {
    "openai": {
        "base_url": "https://yunwu.ai/v1",
        "api_key": "sk-rmfPKCQYU7yWyX2RDideh1IggooRo8PVh8A42e3wL5zOFxKF",
        "model": "gpt-4o-mini"
    },
    "oneapi": {
        "base_url": "http://139.224.72.218:3000/v1",
        "api_key": "sk-ROhn6RNxulVXhlkZ0713F29093Ea49AcAcA29b96125aF1Ff",
        "model": "qwen-max"
    },
    "qwen": {
        "base_url": "https://dashscope.aliyuncs.com/compatible-mode/v1",
        "api_key": "sk-02f3cdc7ad1f4890a67399825927962d",
        "model": "qwen-max"
    },
    "ollama": {
        "base_url": "http://localhost:11434/v1",
        "api_key": "ollama",
        "model": "deepseek-r1:14b"
    }
}
