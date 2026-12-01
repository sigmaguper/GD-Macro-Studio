#pragma once
#include <cstdint>
#include <string>
#include <vector>

namespace gdm {
struct InputEvent {
    std::uint64_t frame = 0;
    std::uint64_t timestampMicros = 0;
    std::uint8_t player = 1;
    std::uint8_t button = 1;
    bool pressed = false;
};

struct MacroDocument {
    std::string name = "Untitled";
    std::string sourceFormat = "json";
    std::uint32_t schemaVersion = 1;
    std::vector<InputEvent> events;
};
}
