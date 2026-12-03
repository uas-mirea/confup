package conflang;

import java.util.HashMap;
import java.util.Map;

public class ConfDictionary extends ConfParent {

    public Map<String, ConfObject> children = new HashMap<>();

    ConfDictionary(ConfParent parent) {
        super(parent);
    }

    public ConfObject getChildByKey(String key) {
        return children.get(key);
    }
}
