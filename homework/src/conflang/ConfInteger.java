package conflang;

public class ConfInteger extends ConfObject {

    final int value;

    ConfInteger(ConfParent parent, int value) {
        super(parent);
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
