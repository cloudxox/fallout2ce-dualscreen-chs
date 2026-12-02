// Traditional Chinese translations stay in Big5, as the original game does.
// The shared CJK decoder must preserve Big5 and GBK pairs and round-trip text
// entered by the player.

#include <stdio.h>
#include <stdlib.h>

#include <initializer_list>
#include <string>

#include "cjk_charset.h"

using namespace fallout;

#define CHECK(condition)                                                  \
    do {                                                                  \
        if (!(condition)) {                                               \
            fprintf(stderr, "FAIL: line %d: %s\n", __LINE__, #condition); \
            exit(EXIT_FAILURE);                                           \
        }                                                                 \
    } while (false)

namespace {

std::string bytes(std::initializer_list<unsigned char> values)
{
    std::string result;
    for (unsigned char value : values) {
        result.push_back(static_cast<char>(value));
    }
    return result;
}

} // namespace

int main()
{
    const CjkEncoding big5 = CjkEncoding::Big5;
    CHECK(cjkEncodingFromName("Big5") == big5);
    CHECK(cjkEncodingFromName("CP950") == big5);
    CHECK(cjkEncodingFromName("UTF-8") == CjkEncoding::Utf8);
    CHECK(cjkEncodingFromName("GBK") == CjkEncoding::Gbk);
    CHECK(cjkEncodingFromName("unknown") == CjkEncoding::Gbk);

    const std::string traditional = bytes({ 0xA4, 0x4F, 0xB6, 0x71 });
    CHECK(cjkDecodeString(traditional.c_str(), big5) == U"力量");

    int length = 0;
    CHECK(cjkDecodeChar(traditional.c_str(), big5, &length) == U'力');
    CHECK(length == 2);

    // A pair that can begin a UTF-8 sequence but is not valid UTF-8 is still
    // read as Big5.
    CHECK(cjkDecodeString(bytes({ 0xE5, 0xAB }).c_str(), big5) == U"憳");

    // An invalid high byte is not allowed to consume the following ASCII byte.
    CHECK((cjkDecodeString(bytes({ 0xFF, 'A' }).c_str(), big5) == std::u32string { 0xFFFD, U'A' }));

    CHECK(cjkEncodeString(U"力量", big5) == traditional);
    CHECK(cjkDecodeString(cjkEncodeString(U"繁體中文", big5).c_str(), big5) == U"繁體中文");

    // Existing Simplified Chinese support must remain GBK.
    const std::string simplified = bytes({ 0xC1, 0xA6, 0xC1, 0xBF });
    CHECK(cjkDecodeString(simplified.c_str(), CjkEncoding::Gbk) == U"力量");

    printf("cjk_charset_test: ok\n");
    return 0;
}
