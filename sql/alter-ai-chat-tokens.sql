ALTER TABLE `ai_chat`
    ADD COLUMN `prompt_tokens` int DEFAULT NULL COMMENT '输入Token数' AFTER `model`,
    ADD COLUMN `completion_tokens` int DEFAULT NULL COMMENT '输出Token数' AFTER `prompt_tokens`;
