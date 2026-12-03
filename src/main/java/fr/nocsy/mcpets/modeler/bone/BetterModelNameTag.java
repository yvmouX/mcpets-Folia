package fr.nocsy.mcpets.modeler.bone;

import fr.nocsy.mcpets.utils.Utils;
import kr.toxicity.model.api.nms.ModelNametag;

public class BetterModelNameTag implements AbstractNameTag {

    private final ModelNametag delegate;

    public BetterModelNameTag(ModelNametag delegate) {
        this.delegate = delegate;
    }

    @Override
    public void setString(String string) {
        if (string == null || string.isEmpty()) {
            delegate.component(null);
            return;
        }
        delegate.component(Utils.toComponent(string));
    }

    @Override
    public void setVisible(boolean visible) {
        delegate.alwaysVisible(visible);
    }
}
