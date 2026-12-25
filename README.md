# Make Enchanting Fun!
Open an enchanting table, to interface with the new Enchanting Table GUI. Use Lapis, bookshelves, and experience just like usual, but now your skill in Tetris will determine how many enchantments you get on your items  
![Tetris in an enchanting table](https://cdn.modrinth.com/data/cached_images/cf97bce87e881deb9ca6d0acc46833d8fc9143fb.png)

# Choosing How Many Levels

Use your Keyboard to type in a numerical number of level for the level of enchants, and lose levels/10 (rounded up) lapis per trial and the same amount of experience levels once you enchant, where you get six seconds per level of power used. Additionally, to use the maximum 30 levels you must have 15 book shelves near the enchanting table.

# Buy your enchantments! 1000 points per enchantment level
Once all requirements are met, you can press [Start] and play Tetris. The points you collected can be used 1000 / enchantment to add to your item  
Only unenchanted items can be enchanted.
![Buying Enchantments](https://cdn.modrinth.com/data/cached_images/08ef14f7c792e80fef117567eb7b5c31a253b694.png)
# Roman numerals increase after pressing the enchantment
Roman numerals on the end of the button title are increased when clicked, and then once all enchantments wanted are clicked, you press Enchant!
![After Buying](https://cdn.modrinth.com/data/cached_images/2cc4da91f06df237a7c48adf088352fe106f766f.png)


# Controls
Arrows move, soft drop and rotate, `Z` / `X` rotate, `Space` hard drops, `C` holds. All rebindable, and they only act inside the enchanting screen.  
In the enchantment list, click to add a level, shift-click to remove the enchantment, `Enter` to enchant. Long lists are paged.

# Config
`config/entris/config.txt` on the server (or your game folder in single player):

| Key | Default | Meaning |
| --- | --- | --- |
| `pointsPerEnchant` | `1000` | Points per enchantment level |
| `secondsPerLevel` | `6` | Seconds of play per XP level chosen |
| `allowNormalEnchanting` | `true` | Allow the "Take Me Back!" button to vanilla enchanting |
| `disabledEnchantments` | `mending,frost_walker,swift_sneak,soul_speed,curse` | Comma separated; full ids match exactly, other entries match part of the name |
