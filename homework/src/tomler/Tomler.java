package tomler;

import conflang.ConfDictionary;
import conflang.ConfInteger;
import conflang.ConfObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Tomler {

    private StringBuilder output;

    public String serialize(ConfDictionary root) {
        output = new StringBuilder();
        writeDictionary(root, "", true);
        return output.toString();
    }

    private void writeDictionary(
            ConfDictionary dictionary,
            String path,
            boolean isRoot
    ) {
        for (Map.Entry<String, ConfObject> entry
                : dictionary.children.entrySet()) {
            if (entry.getValue() instanceof ConfInteger integer) {
                String key = entry.getKey();

                output.append(key)
                        .append(" = ")
                        .append(integer.getValue())
                        .append('\n');
            }
        }

        List<Map.Entry<String, ConfObject>> nested = new ArrayList<>();
        for (Map.Entry<String, ConfObject> entry
                : dictionary.children.entrySet()) {
            if (entry.getValue() instanceof ConfDictionary) {
                nested.add(entry);
            }
        }

        for (Map.Entry<String, ConfObject> entry : nested) {
            String key = entry.getKey();
            String newPath = path.isEmpty() ? key : path + "." + key;
            ConfDictionary child = (ConfDictionary) entry.getValue();
            if (!output.isEmpty()) {
                output.append('\n');
            }
            output.append('[').append(newPath).append("]\n");
            writeDictionary(child, newPath, false);
        }
    }
}