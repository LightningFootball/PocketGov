package com.pocketgov.aiassitant;

import com.pocketgov.aiassitant.model.ChatMessage;

import java.util.List;

/**
 * Defines the contract between View and Presenter for AI assistant functionality
 *
 * @author Zerun Li @u8014096
 */
public interface AiassitantContract {

    /**
     * Defines operations available to the View layer
     */
    interface View {
        /**
         * Display message list
         *
         * @param messages list of messages
         */
        void displayMessages(List<ChatMessage> messages);

        /**
         * Add new message to UI
         *
         * @param message new message
         */
        void addMessage(ChatMessage message);

        /**
         * Show loading state
         */
        void showLoading();

        /**
         * Hide loading state
         */
        void hideLoading();

        /**
         * Show error message
         *
         * @param errorMessage error message
         */
        void showError(String errorMessage);

        /**
         * Clear input field
         */
        void clearInput();

        /**
         * Enable send button
         */
        void enableSendButton();

        /**
         * Disable send button
         */
        void disableSendButton();
    }

    /**
     * Defines operations available to the Presenter layer
     */
    interface Presenter {
        /**
         * Set View
         *
         * @param view View interface
         */
        void attachView(View view);

        /**
         * Detach View
         */
        void detachView();

        /**
         * Initialize chat
         *
         * @param contextJson context JSON for background
         */
        void initChat(String contextJson);

        /**
         * Send user message
         *
         * @param messageText user message text
         */
        void sendUserMessage(String messageText);

        /**
         * Get all messages
         *
         * @return list of messages
         */
        List<ChatMessage> getAllMessages();
    }
}
