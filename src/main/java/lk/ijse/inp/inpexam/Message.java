package lk.ijse.inp.inpexam;

import java.io.Serializable;


//implements Serializable interface it helps to data types convert to byte and . clients can sending their information smoothly
public class Message implements Serializable {
    private final String sender;
    private final String content;
    private final boolean text;

// create constructor
    public Message(String sender, String content) {
        this.sender = sender;
        this.content = content;
        this.text = false;
    }
// use getter methods
    public String getSender() {
        return sender;
    }
    public String getContent() {
        return content;
    }
    public boolean isText() {
        return text;
    }
}
