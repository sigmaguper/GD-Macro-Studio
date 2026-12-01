#include <Geode/Geode.hpp>
#include <Geode/ui/Popup.hpp>
#include <Geode/modify/MenuLayer.hpp>
#include <Geode/modify/PauseLayer.hpp>
#include <gdm/MacroRecorder.hpp>

using namespace geode::prelude;

namespace {
gdm::MacroRecorder g_recorder;

enum class StudioPage {
    Home,
    Recorder,
    Timeline,
    Settings
};

class StudioPopup final : public geode::Popup<> {
protected:
    StudioPage m_page = StudioPage::Home;

    bool init(StudioPage page) {
        if (!Popup::init(360.f, 232.f)) return false;
        m_page = page;
        this->setTitle("GD Macro Studio");

        auto size = m_mainLayer->getContentSize();

        // xdBot-inspired indigo/violet workspace. The panel is deliberately
        // built from native Geode/Cocos nodes so it scales on Android64.
        auto panel = CCLayerColor::create(ccc4(24, 28, 76, 238));
        panel->setContentSize(size);
        panel->setPosition({0.f, 0.f});
        m_mainLayer->addChild(panel, -2);

        auto top = CCLayerColor::create(ccc4(48, 53, 142, 255));
        top->setContentSize({size.width, 34.f});
        top->setPosition({0.f, size.height - 34.f});
        m_mainLayer->addChild(top, -1);

        auto accent = CCLayerColor::create(ccc4(115, 75, 205, 255));
        accent->setContentSize({4.f, size.height - 34.f});
        accent->setPosition({0.f, 0.f});
        m_mainLayer->addChild(accent, -1);

        auto subtitle = CCLabelBMFont::create(
            "MACRO CONTROL  /  ANDROID64", "chatFont.fnt"
        );
        subtitle->setScale(0.42f);
        subtitle->setAnchorPoint({0.f, 0.5f});
        subtitle->setPosition({14.f, size.height - 17.f});
        m_mainLayer->addChild(subtitle, 2);

        auto status = CCLabelBMFont::create(
            g_recorder.isRecording() ? "● RECORDING" : "● READY",
            "goldFont.fnt"
        );
        status->setScale(0.43f);
        status->setColor(g_recorder.isRecording() ? ccc3(255, 105, 120) : ccc3(130, 235, 190));
        status->setAnchorPoint({1.f, 0.5f});
        status->setPosition({size.width - 16.f, size.height - 17.f});
        m_mainLayer->addChild(status, 2);

        auto sidebar = CCLayerColor::create(ccc4(15, 19, 57, 220));
        sidebar->setContentSize({104.f, size.height - 38.f});
        sidebar->setPosition({0.f, 0.f});
        m_mainLayer->addChild(sidebar, -1);

        auto addLabel = [this](char const* value, CCPoint pos, float scale, ccColor3B color) {
            auto label = CCLabelBMFont::create(value, "bigFont.fnt");
            label->setScale(scale);
            label->setColor(color);
            label->setAnchorPoint({0.f, 0.5f});
            label->setPosition(pos);
            m_mainLayer->addChild(label, 3);
            return label;
        };

        addLabel("WORKSPACE", {12.f, size.height - 52.f}, 0.38f, ccc3(157, 165, 235));
        addNavButton("OVERVIEW", StudioPage::Home,  {52.f, 145.f});
        addNavButton("RECORDER", StudioPage::Recorder, {52.f, 111.f});
        addNavButton("TIMELINE", StudioPage::Timeline, {52.f, 77.f});
        addNavButton("SETTINGS", StudioPage::Settings, {52.f, 43.f});

        auto heading = addLabel(pageTitle(), {120.f, size.height - 58.f}, 0.62f, ccc3(255, 255, 255));
        (void)heading;

        switch (m_page) {
            case StudioPage::Home: buildHome(); break;
            case StudioPage::Recorder: buildRecorder(); break;
            case StudioPage::Timeline: buildTimeline(); break;
            case StudioPage::Settings: buildSettings(); break;
        }

        return true;
    }

    char const* pageTitle() const {
        switch (m_page) {
            case StudioPage::Home: return "DASHBOARD";
            case StudioPage::Recorder: return "RECORDER";
            case StudioPage::Timeline: return "TIMELINE";
            case StudioPage::Settings: return "SETTINGS";
        }
        return "MACRO STUDIO";
    }

    void addNavButton(char const* title, StudioPage page, CCPoint pos) {
        auto sprite = ButtonSprite::create(title, 82, 0, 0.48f, false, "goldFont.fnt", "GJ_button_05.png", 22.f);
        auto item = CCMenuItemSpriteExtra::create(sprite, this, menu_selector(StudioPopup::onNavigate));
        item->setTag(static_cast<int>(page));
        auto menu = CCMenu::create();
        menu->setPosition(pos);
        menu->addChild(item);
        m_mainLayer->addChild(menu, 5);
    }

    void addActionButton(char const* title, SEL_MenuHandler callback, CCPoint pos, char const* frame = "GJ_button_01.png") {
        auto sprite = ButtonSprite::create(title, 104, 0, 0.55f, false, "goldFont.fnt", frame, 28.f);
        auto item = CCMenuItemSpriteExtra::create(sprite, this, callback);
        auto menu = CCMenu::create();
        menu->setPosition(pos);
        menu->addChild(item);
        m_mainLayer->addChild(menu, 5);
    }

    void addInfo(char const* text, CCPoint pos, float scale = 0.48f) {
        auto label = CCLabelBMFont::create(text, "chatFont.fnt");
        label->setScale(scale);
        label->setAnchorPoint({0.f, 0.5f});
        label->setPosition(pos);
        label->setColor(ccc3(214, 219, 255));
        m_mainLayer->addChild(label, 3);
    }

    void buildHome() {
        addInfo("SESSION STATUS", {120.f, 139.f}, 0.42f);
        addInfo(g_recorder.isRecording() ? "Recording is active" : "Ready for a session", {120.f, 119.f});
        addInfo(fmt::format("Events in memory: {}", g_recorder.document().events.size()).c_str(), {120.f, 94.f});
        addInfo("Choose a section from the left navigation.", {120.f, 68.f}, 0.42f);
        addInfo("xdBot-inspired indigo / violet theme", {120.f, 45.f}, 0.40f);
        addActionButton("OPEN RECORDER", menu_selector(StudioPopup::onOpenRecorder), {245.f, 18.f});
    }

    void buildRecorder() {
        addInfo("RECORDING CONTROLS", {120.f, 139.f}, 0.42f);
        addInfo(g_recorder.isRecording() ? "Status: RECORDING" : "Status: STOPPED", {120.f, 115.f});
        addInfo(fmt::format("Captured events: {}", g_recorder.document().events.size()).c_str(), {120.f, 92.f});
        addInfo("Input capture engine is not connected yet.", {120.f, 66.f}, 0.40f);
        addActionButton(g_recorder.isRecording() ? "STOP" : "START", menu_selector(StudioPopup::onToggleRecording), {245.f, 22.f});
    }

    void buildTimeline() {
        addInfo("MACRO TIMELINE", {120.f, 139.f}, 0.42f);
        addInfo(fmt::format("Macro: {}", g_recorder.document().name).c_str(), {120.f, 112.f});
        addInfo(fmt::format("Events: {}", g_recorder.document().events.size()).c_str(), {120.f, 88.f});
        addInfo("Timeline editing and playback are not", {120.f, 62.f}, 0.39f);
        addInfo("implemented in this prototype.", {120.f, 45.f}, 0.39f);
    }

    void buildSettings() {
        addInfo("BOT CONFIGURATION", {120.f, 139.f}, 0.42f);
        addInfo("Accuracy: Frame Fixes (planned)", {120.f, 113.f});
        addInfo("Frame Offset: 0", {120.f, 91.f});
        addInfo("Frame Stepper: K  /  Step: G", {120.f, 69.f});
        addInfo("Hold Forward: H", {120.f, 47.f});
        addInfo("These are UI previews, not active binds.", {120.f, 24.f}, 0.37f);
    }

    void onNavigate(CCObject* sender) {
        auto page = static_cast<StudioPage>(sender->getTag());
        open(page);
    }

    void onOpenRecorder(CCObject*) { open(StudioPage::Recorder); }

    void onToggleRecording(CCObject*) {
        if (g_recorder.isRecording()) {
            g_recorder.stop();
            Notification::create("Recording stopped", NotificationIcon::Success)->show();
        } else {
            g_recorder.start();
            Notification::create("Recording session started", NotificationIcon::Info)->show();
        }
        open(StudioPage::Recorder);
    }

    void open(StudioPage page) {
        this->removeFromParentAndCleanup(true);
        StudioPopup::create(page)->show();
    }

public:
    static StudioPopup* create(StudioPage page = StudioPage::Home) {
        auto ret = new StudioPopup();
        if (ret->init(page)) {
            ret->autorelease();
            return ret;
        }
        delete ret;
        return nullptr;
    }
};

void showStudio() {
    StudioPopup::create()->show();
}
}

class $modify(GDMacroMenuLayer, MenuLayer) {
    bool init() {
        if (!MenuLayer::init()) return false;
        if (!Mod::get()->getSettingValue<bool>("floating-button")) return true;

        auto menu = CCMenu::create();
        menu->setID("gdm-floating-menu"_spr);
        auto label = CCLabelBMFont::create("MACRO", "goldFont.fnt");
        label->setScale(0.42f);
        auto button = CCMenuItemSpriteExtra::create(
            label, this, menu_selector(GDMacroMenuLayer::onOpenStudio)
        );
        button->setID("gdm-floating-button"_spr);
        menu->addChild(button);
        auto win = CCDirector::sharedDirector()->getWinSize();
        menu->setPosition({win.width - 48.f, win.height * 0.55f});
        this->addChild(menu, 1000);
        return true;
    }

    void onOpenStudio(CCObject*) { showStudio(); }
};

class $modify(GDMacroPauseLayer, PauseLayer) {
    void customSetup() {
        PauseLayer::customSetup();
        if (!Mod::get()->getSettingValue<bool>("pause-button")) return;
        auto menu = this->getChildByID("left-button-menu");
        if (!menu) menu = this->getChildByID("right-button-menu");
        if (!menu) {
            log::warn("Macro Studio: pause menu button container not found");
            return;
        }
        auto label = CCLabelBMFont::create("MACRO", "goldFont.fnt");
        label->setScale(0.38f);
        auto button = CCMenuItemSpriteExtra::create(
            label, this, menu_selector(GDMacroPauseLayer::onOpenStudio)
        );
        button->setID("gdm-pause-button"_spr);
        menu->addChild(button);
        menu->updateLayout();
    }

    void onOpenStudio(CCObject*) { showStudio(); }
};
