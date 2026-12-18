"""Draws src/main/resources/assets/potion_arrows/textures/gui/container/fletching_table.png.

Vanilla-style panel (176x166 on a 256x256 sheet) with the slots of FletchingMenu: arrows, potion and
dragon's breath, a progress arrow and the result, plus the player's inventory. No dependencies:
writes the PNG itself. Run: python3 tools/fletching_table_gui.py
"""
import struct
import zlib
from pathlib import Path

W = H = 256
PANEL_W, PANEL_H = 176, 166
CLEAR = (0, 0, 0, 0)
BLACK = (0, 0, 0, 255)
WHITE = (255, 255, 255, 255)
PANEL = (198, 198, 198, 255)
SHADOW = (85, 85, 85, 255)
SLOT_DARK = (55, 55, 55, 255)
SLOT = (139, 139, 139, 255)
HINT = (120, 120, 120, 255)  # Item outlines in empty slots, slightly darker than the slot

px = [[CLEAR] * W for _ in range(H)]


def put(x, y, c):
    px[y][x] = c


def rect(x, y, w, h, c):
    for j in range(y, y + h):
        for i in range(x, x + w):
            put(i, j, c)


def panel():
    rect(0, 0, PANEL_W, PANEL_H, PANEL)
    # Black outline with rounded corners
    for i in range(2, PANEL_W - 2):
        put(i, 0, BLACK)
        put(i, PANEL_H - 1, BLACK)
    for j in range(2, PANEL_H - 2):
        put(0, j, BLACK)
        put(PANEL_W - 1, j, BLACK)
    for (cx, cy) in ((0, 0), (1, 0), (0, 1), (PANEL_W - 1, 0), (PANEL_W - 2, 0), (PANEL_W - 1, 1),
                     (0, PANEL_H - 1), (1, PANEL_H - 1), (0, PANEL_H - 2),
                     (PANEL_W - 1, PANEL_H - 1), (PANEL_W - 2, PANEL_H - 1), (PANEL_W - 1, PANEL_H - 2)):
        put(cx, cy, CLEAR)
    put(1, 1, BLACK)
    put(PANEL_W - 2, 1, BLACK)
    put(1, PANEL_H - 2, BLACK)
    put(PANEL_W - 2, PANEL_H - 2, BLACK)
    # Light top-left, dark bottom-right bevel
    rect(2, 1, PANEL_W - 5, 2, WHITE)
    rect(1, 2, 2, PANEL_H - 5, WHITE)
    put(3, 3, WHITE)
    rect(4, PANEL_H - 3, PANEL_W - 5, 2, SHADOW)
    rect(PANEL_W - 3, 4, 2, PANEL_H - 5, SHADOW)
    put(PANEL_W - 4, PANEL_H - 4, SHADOW)


def slot(x, y, size=18):
    """Slot frame whose item sits at (x + 1, y + 1) for an 18x18 slot."""
    rect(x, y, size, size, SLOT)
    rect(x, y, size - 1, 1, SLOT_DARK)
    rect(x, y, 1, size - 1, SLOT_DARK)
    rect(x + 1, y + size - 1, size - 1, 1, WHITE)
    rect(x + size - 1, y + 1, 1, size - 1, WHITE)


def item_slot(item_x, item_y):
    slot(item_x - 1, item_y - 1)


def hint_arrow(x, y):
    """Diagonal arrow outline in the 16x16 item area at (x, y)."""
    for k in range(3, 13):
        put(x + k, y + 15 - k, HINT)
    for (i, j) in ((10, 2), (11, 2), (12, 2), (13, 2), (13, 3), (13, 4), (13, 5)):  # Head
        put(x + i, y + j, HINT)
    for (i, j) in ((2, 11), (2, 12), (3, 13), (4, 13), (1, 13), (2, 14)):  # Fletching
        put(x + i, y + j, HINT)


def hint_bottle(x, y, wide_neck=False):
    """Potion bottle outline; dragon's breath has a wider neck."""
    neck = (6, 10) if wide_neck else (7, 9)
    for i in range(neck[0], neck[1]):
        put(x + i, y + 2, HINT)
    for j in range(3, 7):
        put(x + neck[0], y + j, HINT)
        put(x + neck[1] - 1, y + j, HINT)
    for j in range(7, 14):
        put(x + 3, y + j, HINT)
        put(x + 12, y + j, HINT)
    for i in range(4, 12):
        put(x + i, y + 6, HINT)
        put(x + i, y + 14, HINT)


def progress_arrow(x, y):
    """Right-pointing arrow 22x15, as in the furnace."""
    rect(x, y + 5, 15, 5, SLOT)
    for k in range(8):
        rect(x + 14 + k, y + k, 1, 15 - 2 * k, SLOT)


panel()
item_slot(26, 47)
hint_arrow(26, 47)
item_slot(48, 47)
hint_bottle(48, 47)
item_slot(70, 47)
hint_bottle(70, 47, wide_neck=True)
progress_arrow(92, 48)
slot(119, 42, 26)  # Big result frame, item at (124, 47)
for row in range(3):
    for col in range(9):
        item_slot(8 + col * 18, 84 + row * 18)
for col in range(9):
    item_slot(8 + col * 18, 142)


def png(path):
    raw = b"".join(b"\x00" + bytes(c for p in row for c in p) for row in px)

    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xFFFFFFFF)

    data = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", W, H, 8, 6, 0, 0, 0))
    data += chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
    path.write_bytes(data)


root = Path(__file__).resolve().parent.parent
png(root / "src/main/resources/assets/potion_arrows/textures/gui/container/fletching_table.png")
