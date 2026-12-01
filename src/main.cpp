#include <Geode/Geode.hpp>
#include <Geode/modify/MenuLayer.hpp>
#include <Geode/modify/PauseLayer.hpp>
#include <gdm/MacroRecorder.hpp>

using namespace geode::prelude;

namespace {
gdm::MacroRecorder g_recorder;

void showStudio();
void showRecorder();
void showTimeline();

void showTimeline() {
    auto const& events = g_recorder.document().events;
    auto message = fmt::format(
        "Macro: {}\nRecorded events: {}\n\n"
        "The timeline view is ready for recorded event data. "
        "Live game-input capture is the next implementation step.",
        g_recorder.document().name,
        events.size()
    );
    createQuickPopup(
        "GD Macro Studio - Timeline", message, "Back", "Close",
        [](FLAlertLayer*, bool back) {
            if (back) showStudio();
        }
    );
}

void showRecorder() {
    auto recording = g_recorder.isRecording();
    auto const& events = g_recorder.document().events;
    auto message = fmt::format(
        "RECORDER\nStatus: {}\nEvents: {}\n\n"
        "This build provides the recorder controls and session state. "
        "Automatic capture of Geometry Dash input is not connected yet.",
        recording ? "RECORDING" : "STOPPED",
        events.size()
    );
    createQuickPopup(
        "GD Macro Studio - Recorder", message,
        recording ? "Stop" : "Start", "Back",
        [](FLAlertLayer*, bool action) {
            if (action) {
                if (g_recorder.isRecording()) {
                    g_recorder.stop();
                    Notification::create("Recording stopped", NotificationIcon::Success)->show();
                } else {
                    g_recorder.start();
                    Notification::create("Recording started", NotificationIcon::Info)->show();
                }
                showRecorder();
            } else {
                showStudio();
            }
        }
    );
}

void showStudio() {
    auto message = fmt::format(
        "GD MACRO STUDIO\n\n"
        "Recorder: {}\n"
        "Events in session: {}\n\n"
        "Choose a workspace. Playback and file-format import/export "
        "will be enabled after their engines are implemented.",
        g_recorder.isRecording() ? "Recording" : "Ready",
        g_recorder.document().events.size()
    );
    createQuickPopup(
        "GD Macro Studio", message, "Recorder", "Timeline",
        [](FLAlertLayer*, bool selected) {
            if (selected) showRecorder();
            else showTimeline();
        }
    );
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

    void onOpenStudio(CCObject*) {
        showStudio();
    }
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

    void onOpenStudio(CCObject*) {
        showStudio();
    }
};
