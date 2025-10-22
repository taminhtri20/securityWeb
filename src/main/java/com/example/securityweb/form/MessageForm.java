package com.example.securityweb.form;

import lombok.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class MessageForm implements ErrorForm {
    MessageCode code;
    Map<Integer, String> values;

    public MessageForm(MessageCode code) {
        this.code = code;
    }

    public MessageForm(MessageCode code, String... values) {
        Map<Integer, String> temp = new HashMap<>();
        for (int key = 0; key < values.length; key++) {
            temp.put(key, values[key]);
        }
        this.code = code;
        this.values = temp;
    }

    public MessageForm(MessageCode code, List<String> values) {
        Map<Integer, String> temp = new HashMap<>();
        for (int key = 0; key < values.size(); key++) {
            temp.put(key, values.get(key));
        }
        this.code = code;
        this.values = temp;
    }

    public MessageForm(String code, List<String> values) {
        MessageCode messageCode = MessageCode.getMessageCode(code);
        Map<Integer, String> temp = new HashMap<>();
        for (int key = 0; key < values.size(); key++) {
            temp.put(key, values.get(key));
        }
        this.code = messageCode;
        this.values = temp;
    }
}
