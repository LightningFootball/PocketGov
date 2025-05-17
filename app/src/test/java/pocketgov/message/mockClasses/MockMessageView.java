package pocketgov.message.mockClasses;

import com.pocketgov.message.turn.model.Chat;
import com.pocketgov.message.turn.model.Message;
import com.pocketgov.message.turn.ChatContract;
import com.pocketgov.message.turn.model.UserState;

import java.util.ArrayList;
import java.util.List;
/**
 * Mock implementation of the ChatContract.MessageView interface for testing purposes.
 *
 * @author Zhongwei Zhang @u7873779
 */
public class MockMessageView implements ChatContract.MessageView {

    public boolean isError;
    public List<Message> messages = new ArrayList<>();
    public List<Chat> chats = new ArrayList<>();
    public UserState userState;
    @Override
    public void showLoading() {
        // Mock implementation
    }

    @Override
    public void hideLoading() {
        // Mock implementation
    }

    @Override
    public void showError(String message) {
        this.isError = true;

    }



    @Override
    public void showMessageList(List<Message> messages) {
        this.messages = messages;

    }

    @Override
    public void showChatList(List<Chat> chats) {
        if(this.chats==null) {
            this.chats = new ArrayList<>(chats);
        }
        else{
            this.chats.addAll(chats);
        }


    }


    @Override
    public void updateChat(Chat chat) {


    }

    @Override
    public void addMessage(Message message) {
        this.messages.add(message);

    }

    @Override
    public UserState getUserState() {
        return userState;
    }
    public void setUserState(UserState userState) {
        this.userState = userState;

    }


}
