#pragma once
#include "MacroData.hpp"

namespace gdm {
class MacroRecorder {
public:
    void start();
    void stop();
    void clear();
    void record(InputEvent const& event);
    bool isRecording() const;
    MacroDocument const& document() const;
private:
    bool m_recording = false;
    MacroDocument m_document;
};
}
