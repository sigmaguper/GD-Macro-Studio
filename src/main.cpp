#include <Geode/Geode.hpp>
#include <Geode/modify/MenuLayer.hpp>
#include <Geode/modify/PauseLayer.hpp>

using namespace geode::prelude;

namespace {
bool g_studioOpen = false;

void openStudioInfo() {
    FLAlertLayer::create(
        "GD Macro Studio",
        "Project foundation loaded. Recorder, playback, format adapters, "
        "and renderer are being implemented in separate modules.",
        "Close"
    )->show();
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
        openStudioInfo();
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
        openStudioInfo();
    }
};
