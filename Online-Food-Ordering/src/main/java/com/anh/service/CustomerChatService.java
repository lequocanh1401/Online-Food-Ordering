package com.anh.service;

import com.anh.model.Food;
import com.anh.request.ChatRagRequest;
import com.anh.response.ChatRagResponse;

public interface CustomerChatService {
    ChatRagResponse chat(ChatRagRequest request);

    default void refreshFoodEmbeddingAsync(Food food) {
    }

    default void evictFoodEmbedding(Long foodId) {
    }
}
