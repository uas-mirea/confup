package conflang;

public abstract class ConfObject {

    private final ConfParent parent;

    ConfObject(ConfParent parent) {
        this.parent = parent;
    }

    public ConfParent getParent() {
        return parent;
    }
}
