#include <gdm/MacroRecorder.hpp>

namespace gdm {
void MacroRecorder::start() {
    m_document.events.clear();
    m_recording = true;
}
void MacroRecorder::stop() { m_recording = false; }
void MacroRecorder::clear() {
    m_document.events.clear();
    m_recording = false;
}
void MacroRecorder::record(InputEvent const& event) {
    if (m_recording) m_document.events.push_back(event);
}
bool MacroRecorder::isRecording() const { return m_recording; }
MacroDocument const& MacroRecorder::document() const { return m_document; }
}
