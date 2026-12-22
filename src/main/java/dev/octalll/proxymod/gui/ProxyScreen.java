package dev.octalll.proxymod.gui;

import dev.octalll.proxymod.Proxy;
import dev.octalll.proxymod.ProxyConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class ProxyScreen extends Screen {

    private static final int PANEL_COLOR = 0x80000000;
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final int MUTED_COLOR = 0xFFBBBBBB;
    private static final int ERROR_COLOR = 0xFFFF5555;

    private static final int MAX_PANEL_WIDTH = 220;
    private static final int PANEL_HEIGHT = 198;
    private static final int PADDING = 8;
    private static final int GAP = 4;

    private static final int LABEL_WIDTH = 50;
    private static final int FIELD_HEIGHT = 20;
    private static final int FORM_ROW = FIELD_HEIGHT + GAP;

    private static final int LIST_HEADER_HEIGHT = 24;
    private static final int LIST_ROW = ProxyRow.HEIGHT + GAP;
    private static final int VISIBLE_ROWS = (PANEL_HEIGHT - LIST_HEADER_HEIGHT) / LIST_ROW;

    private final Screen parent;
    private final ProxyConfig config = ProxyConfig.get();

    private final RoundButton socks4Button = button("SOCKS4", () -> selectType(Proxy.Type.SOCKS4));
    private final RoundButton socks5Button = button("SOCKS5", () -> selectType(Proxy.Type.SOCKS5));
    private final RoundTextField addressField = new RoundTextField("IP Address:Port");
    private final RoundTextField usernameField = new RoundTextField("Username");
    private final RoundTextField passwordField = new RoundTextField("Password");
    private final RoundButton applyButton = button("Apply", this::apply);
    private final RoundButton backButton = button("Go Back", this::onClose);
    private final RoundButton resetButton = button("Reset", this::reset);
    private final List<RoundButton> listButtons = new ArrayList<>();

    private Proxy.Type type;
    private boolean addressInvalid;
    private int scroll;

    private int panelWidth;
    private int panelY;
    private int formX;
    private int listX;

    public ProxyScreen(Screen parent) {
        super(Minecraft.getInstance(), InterFont.INSTANCE, Component.literal("Proxy"));
        this.parent = parent;

        if (config.active() != null) {
            fillForm(config.active());
        } else {
            clearForm();
        }
    }

    @Override
    protected void init() {
        panelWidth = Math.min(MAX_PANEL_WIDTH, (width - 3 * PADDING) / 2);
        panelY = Math.max(30, (height - PANEL_HEIGHT) / 2);
        formX = width / 2 - PADDING / 2 - panelWidth;
        listX = width / 2 + PADDING / 2;

        layoutForm();
        refreshList();
    }

    private void layoutForm() {
        int x = formX + PADDING + LABEL_WIDTH;
        int fullWidth = panelWidth - 2 * PADDING - LABEL_WIDTH;
        int halfWidth = (fullWidth - GAP) / 2;
        int rightHalfX = x + fullWidth - halfWidth;

        int y = panelY + PADDING;
        socks4Button.setRectangle(halfWidth, FIELD_HEIGHT, x, y);
        socks5Button.setRectangle(halfWidth, FIELD_HEIGHT, rightHalfX, y);

        y += FORM_ROW;
        addressField.setRectangle(fullWidth, FIELD_HEIGHT, x, y);

        y += FORM_ROW + 16;
        usernameField.setRectangle(fullWidth, FIELD_HEIGHT, x, y);

        y += FORM_ROW;
        passwordField.setRectangle(fullWidth, FIELD_HEIGHT, x, y);

        y += FORM_ROW + GAP;
        applyButton.setRectangle(fullWidth, FIELD_HEIGHT, x, y);

        y += FORM_ROW;
        backButton.setRectangle(halfWidth, FIELD_HEIGHT, x, y);
        resetButton.setRectangle(halfWidth, FIELD_HEIGHT, rightHalfX, y);

        addRenderableWidget(socks4Button);
        addRenderableWidget(socks5Button);
        addRenderableWidget(addressField);
        addRenderableWidget(usernameField);
        addRenderableWidget(passwordField);
        addRenderableWidget(applyButton);
        addRenderableWidget(backButton);
        addRenderableWidget(resetButton);
    }

    private void refreshList() {
        listButtons.forEach(this::removeWidget);
        listButtons.clear();

        List<Proxy> stored = config.stored();
        scroll = Mth.clamp(scroll, 0, Math.max(0, stored.size() - VISIBLE_ROWS));
        int end = Math.min(stored.size(), scroll + VISIBLE_ROWS);

        for (int i = scroll; i < end; i++) {
            addListRow(i, stored.get(i));
        }
    }

    private void addListRow(int index, Proxy proxy) {
        int x = listX + PADDING;
        int y = panelY + LIST_HEADER_HEIGHT + (index - scroll) * LIST_ROW;
        int removeWidth = 20;
        int rowWidth = panelWidth - 2 * PADDING - GAP - removeWidth;

        ProxyRow row = new ProxyRow(x, y, rowWidth, index + 1, proxy, () -> use(proxy));
        row.setSelected(proxy.equals(config.active()));

        RoundButton removeButton = button("x", () -> remove(proxy));
        removeButton.setRectangle(removeWidth, ProxyRow.HEIGHT, x + rowWidth + GAP, y);

        listButtons.add(addRenderableWidget(row));
        listButtons.add(addRenderableWidget(removeButton));
    }

    private void apply() {
        try {
            use(Proxy.parse(type, addressField.getValue(), usernameField.getValue(), passwordField.getValue()));
        } catch (IllegalArgumentException e) {
            addressInvalid = true;
        }
    }

    private void use(Proxy proxy) {
        config.use(proxy);
        fillForm(proxy);
        refreshList();
    }

    private void remove(Proxy proxy) {
        config.remove(proxy);
        refreshList();
    }

    private void reset() {
        config.disable();
        clearForm();
        refreshList();
    }

    private void fillForm(Proxy proxy) {
        selectType(proxy.type());
        addressField.setValue(proxy.address());
        usernameField.setValue(proxy.username());
        passwordField.setValue(proxy.password());
        addressInvalid = false;
    }

    private void clearForm() {
        selectType(Proxy.Type.SOCKS5);
        addressField.setValue("");
        usernameField.setValue("");
        passwordField.setValue("");
        addressInvalid = false;
    }

    private void selectType(Proxy.Type type) {
        this.type = type;
        socks4Button.setSelected(type == Proxy.Type.SOCKS4);
        socks5Button.setSelected(type == Proxy.Type.SOCKS5);

        // SOCKS4 has no passwords, only a username.
        passwordField.visible = type == Proxy.Type.SOCKS5;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll -= Mth.sign(scrollY);
        refreshList();
        return true;
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);

        RoundedBox.draw(graphics, formX, panelY, panelWidth, PANEL_HEIGHT, PANEL_COLOR);
        RoundedBox.draw(graphics, listX, panelY, panelWidth, PANEL_HEIGHT, PANEL_COLOR);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        drawLabel(graphics, "Type", socks4Button.getY());
        drawLabel(graphics, "IP:Port", addressField.getY());
        drawLabel(graphics, "Username", usernameField.getY());

        if (passwordField.visible) {
            drawLabel(graphics, "Password", passwordField.getY());
        }

        int formCenter = applyButton.getX() + applyButton.getWidth() / 2;
        drawCentered(graphics, "Login (optional)", formCenter, usernameField.getY() - 13, MUTED_COLOR);
        drawCentered(graphics, "Stored Proxies", listX + panelWidth / 2, panelY + PADDING, TEXT_COLOR);
        drawStatus(graphics, formCenter, resetButton.getBottom() + PADDING);
    }

    private void drawStatus(GuiGraphicsExtractor graphics, int centerX, int y) {
        Proxy active = config.active();

        if (addressInvalid) {
            drawCentered(graphics, "Enter a valid ip:port", centerX, y, ERROR_COLOR);
        } else if (active != null) {
            drawCentered(graphics, "Using " + active.address(), centerX, y, MUTED_COLOR);
        } else {
            drawCentered(graphics, "No proxy in use", centerX, y, MUTED_COLOR);
        }
    }

    private void drawLabel(GuiGraphicsExtractor graphics, String label, int fieldY) {
        graphics.text(font, label, formX + PADDING, fieldY + 6, TEXT_COLOR, false);
    }

    private void drawCentered(GuiGraphicsExtractor graphics, String text, int centerX, int y, int color) {
        graphics.text(font, text, centerX - font.width(text) / 2, y, color, false);
    }

    private static RoundButton button(String label, Runnable action) {
        return new RoundButton(0, 0, 0, FIELD_HEIGHT, Component.literal(label), action);
    }
}
