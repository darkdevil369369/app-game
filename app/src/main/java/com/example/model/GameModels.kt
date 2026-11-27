package com.example.model

enum class MergeChain(val displayName: String, val subtitle: String) {
    COFFEE("Espresso Bar", "Artisan coastal brews"),
    BAKERY("Brick Oven", "Warm harbor pastries"),
    SEAFOOD("Dockside Grill", "Fresh marina catch"),
    GENERATOR("Kitchen Stations", "Tap to craft ingredients")
}

data class MergeItemDef(
    val id: String,
    val name: String,
    val shortLabel: String,
    val chain: MergeChain,
    val tier: Int,
    val maxTier: Int,
    val sellCoins: Int,
    val isGenerator: Boolean = false,
    val spawnsItemId: String? = null,
    val rareSpawnItemId: String? = null,
    val nextTierId: String? = null,
    val description: String
)

data class BoardCell(
    val index: Int,
    val itemId: String? = null,
    val isCobwebbed: Boolean = false,
    val isBubble: Boolean = false,
    val bubbleGemCost: Int = 0
) {
    val isEmpty: Boolean get() = itemId == null
    val canDrag: Boolean get() = itemId != null && !isCobwebbed && !isBubble
}

data class CustomerOrder(
    val orderId: String,
    val customerName: String,
    val customerTitle: String,
    val avatarIndex: Int,
    val requiredItemIds: List<String>,
    val coinReward: Int,
    val xpReward: Int,
    val quote: String
)

enum class Speaker { MAYA, MARCO, NARRATOR }

data class DialogueChoice(
    val label: String,
    val reactionSpeaker: Speaker,
    val reactionText: String,
    val bonusGems: Int = 2
)

data class DialogueBeat(
    val speaker: Speaker,
    val text: String,
    val choices: List<DialogueChoice> = emptyList()
)

data class RenovationTask(
    val id: String,
    val chapter: Int,
    val chapterTitle: String,
    val title: String,
    val subtitle: String,
    val coinCost: Int,
    val rewardGems: Int,
    val rewardEnergy: Int,
    val clueFound: String?,
    val hotspotXFraction: Float,
    val hotspotYFraction: Float,
    val cutscene: List<DialogueBeat>
)

data class JuicePopup(
    val id: Long,
    val cellIndex: Int,
    val text: String,
    val isGold: Boolean = false,
    val isDiscovery: Boolean = false
)

object HarborCatalog {
    const val BOARD_COLS = 6
    const val BOARD_ROWS = 7
    const val BOARD_SIZE = BOARD_COLS * BOARD_ROWS
    const val MAX_ENERGY = 100
    const val ENERGY_REGEN_SECONDS = 20

    val items: List<MergeItemDef> = listOf(
        // Generators
        MergeItemDef(
            id = "gen_coffee",
            name = "Vintage Espresso Machine",
            shortLabel = "Espresso",
            chain = MergeChain.GENERATOR,
            tier = 1,
            maxTier = 1,
            sellCoins = 0,
            isGenerator = true,
            spawnsItemId = "coffee_1",
            rareSpawnItemId = "coffee_2",
            description = "Tap (1 ⚡) to brew fresh Coffee Beans for the bar."
        ),
        MergeItemDef(
            id = "gen_bakery",
            name = "Harbor Brick Oven",
            shortLabel = "Oven",
            chain = MergeChain.GENERATOR,
            tier = 1,
            maxTier = 1,
            sellCoins = 0,
            isGenerator = true,
            spawnsItemId = "bakery_1",
            rareSpawnItemId = "bakery_2",
            description = "Tap (1 ⚡) to bake Flour Sacks and golden pastries."
        ),
        MergeItemDef(
            id = "gen_seafood",
            name = "Dockside Ice Crate",
            shortLabel = "Catch",
            chain = MergeChain.GENERATOR,
            tier = 1,
            maxTier = 1,
            sellCoins = 0,
            isGenerator = true,
            spawnsItemId = "seafood_1",
            rareSpawnItemId = "seafood_2",
            description = "Tap (1 ⚡) to pull Fresh Shrimp from the morning catch."
        ),

        // Coffee Chain (6 tiers)
        MergeItemDef("coffee_1", "Roasted Beans", "Beans", MergeChain.COFFEE, 1, 6, 2, nextTierId = "coffee_2", description = "Single-origin harbor roast beans."),
        MergeItemDef("coffee_2", "Espresso Shot", "Shot", MergeChain.COFFEE, 2, 6, 5, nextTierId = "coffee_3", description = "Rich golden crema in a warm ceramic cup."),
        MergeItemDef("coffee_3", "Velvet Latte", "Latte", MergeChain.COFFEE, 3, 6, 12, nextTierId = "coffee_4", description = "Silky foam swirl loved by marina regulars."),
        MergeItemDef("coffee_4", "Iced Caramel", "Caramel", MergeChain.COFFEE, 4, 6, 26, nextTierId = "coffee_5", description = "Chilled espresso ribbons over sea-salt caramel."),
        MergeItemDef("coffee_5", "Sunset Frappe", "Frappe", MergeChain.COFFEE, 5, 6, 55, nextTierId = "coffee_6", description = "Whipped mocha crown dusted with cinnamon."),
        MergeItemDef("coffee_6", "Royal Cold Brew", "Royal Brew", MergeChain.COFFEE, 6, 6, 120, nextTierId = null, description = "Signature gold-leaf carafe worth a fortune."),

        // Bakery Chain (6 tiers)
        MergeItemDef("bakery_1", "Artisan Flour", "Flour", MergeChain.BAKERY, 1, 6, 2, nextTierId = "bakery_2", description = "Stone-milled pastry flour."),
        MergeItemDef("bakery_2", "Butter Croissant", "Croissant", MergeChain.BAKERY, 2, 6, 5, nextTierId = "bakery_3", description = "Flaky golden crescent fresh from the bricks."),
        MergeItemDef("bakery_3", "Berry Muffin", "Muffin", MergeChain.BAKERY, 3, 6, 12, nextTierId = "bakery_4", description = "Bursting with wild coastal blueberries."),
        MergeItemDef("bakery_4", "Glazed Donut Box", "Donuts", MergeChain.BAKERY, 4, 6, 26, nextTierId = "bakery_5", description = "Pink strawberry glaze with golden sprinkles."),
        MergeItemDef("bakery_5", "Berry Shortcake", "Shortcake", MergeChain.BAKERY, 5, 6, 55, nextTierId = "bakery_6", description = "Layered vanilla sponge & chilled cream."),
        MergeItemDef("bakery_6", "Grand Gala Cake", "Gala Cake", MergeChain.BAKERY, 6, 6, 120, nextTierId = null, description = "Three-tier coastal celebration showstopper."),

        // Seafood Chain (6 tiers)
        MergeItemDef("seafood_1", "Fresh Shrimp", "Shrimp", MergeChain.SEAFOOD, 1, 6, 2, nextTierId = "seafood_2", description = "Caught at dawn off Lighthouse Pier."),
        MergeItemDef("seafood_2", "Garlic Skewers", "Skewers", MergeChain.SEAFOOD, 2, 6, 5, nextTierId = "seafood_3", description = "Char-grilled with lemon & Mediterranean herbs."),
        MergeItemDef("seafood_3", "Crispy Calamari", "Calamari", MergeChain.SEAFOOD, 3, 6, 12, nextTierId = "seafood_4", description = "Golden rings served with zesty aioli."),
        MergeItemDef("seafood_4", "Seared Salmon", "Salmon", MergeChain.SEAFOOD, 4, 6, 26, nextTierId = "seafood_5", description = "Crispy-skin fillet glazed with citrus butter."),
        MergeItemDef("seafood_5", "Butter Lobster", "Lobster", MergeChain.SEAFOOD, 5, 6, 55, nextTierId = "seafood_6", description = "VIP yacht-club favorite dripping in garlic butter."),
        MergeItemDef("seafood_6", "Captain's Platter", "Platter", MergeChain.SEAFOOD, 6, 6, 120, nextTierId = null, description = "Legendary grand seafood tower of Harbor Bistro.")
    )

    val itemById: Map<String, MergeItemDef> = items.associateBy { it.id }

    val discoverableItems: List<MergeItemDef> = items.filter { !it.isGenerator }

    val renovationTasks: List<RenovationTask> = listOf(
        RenovationTask(
            id = "task_1_clear_debris",
            chapter = 1,
            chapterTitle = "Smoke on the Pier",
            title = "Clear the Scorched Patio",
            subtitle = "Sweep away the charred tables from last night's fire.",
            coinCost = 40,
            rewardGems = 8,
            rewardEnergy = 25,
            clueFound = "Monogrammed Gold Cufflink ('M.V.') found under the burnt awning.",
            hotspotXFraction = 0.42f,
            hotspotYFraction = 0.68f,
            cutscene = listOf(
                DialogueBeat(
                    Speaker.MAYA,
                    "Grandma's bistro... someone torched the patio right before reopening! Wait—what's glittering beneath this broken chair?"
                ),
                DialogueBeat(
                    Speaker.MARCO,
                    "Rough night, Maya. Lucky for you, my development firm is still willing to buy this waterfront lot—cash today.",
                    choices = listOf(
                        DialogueChoice(
                            "Flash the Gold Cufflink at him",
                            Speaker.MARCO,
                            "Whoa—careful with accusations, Chef. That crest belongs to half the Harbor Council... not just me."
                        ),
                        DialogueChoice(
                            "Hide the clue & test his reaction",
                            Speaker.MARCO,
                            "Suit yourself. Give it three days—when the bills hit, you'll be begging me to sign."
                        )
                    )
                )
            )
        ),
        RenovationTask(
            id = "task_2_stripe_awning",
            chapter = 1,
            chapterTitle = "Smoke on the Pier",
            title = "Hang Coastal Striped Awning",
            subtitle = "Replace the burnt canopy with fresh teal & cream stripes.",
            coinCost = 85,
            rewardGems = 10,
            rewardEnergy = 30,
            clueFound = "Harbor Security Log: The pier cameras went dark at 1:42 AM.",
            hotspotXFraction = 0.66f,
            hotspotYFraction = 0.36f,
            cutscene = listOf(
                DialogueBeat(
                    Speaker.MAYA,
                    "Look at those teal stripes! Already feels like Harbor Bistro is breathing again."
                ),
                DialogueBeat(
                    Speaker.NARRATOR,
                    "A dockhand slips Maya a folded security printout: every marina camera was switched off remotely from the Harbor Office."
                )
            )
        ),
        RenovationTask(
            id = "task_3_fairy_lights",
            chapter = 2,
            chapterTitle = "The Rival's Alibi",
            title = "String Golden Bistro Lights",
            subtitle = "Bring warm evening magic back to the waterfront deck.",
            coinCost = 140,
            rewardGems = 12,
            rewardEnergy = 35,
            clueFound = "Torn Yacht Receipt signed by Deputy Mayor Vance at 1:30 AM.",
            hotspotXFraction = 0.54f,
            hotspotYFraction = 0.46f,
            cutscene = listOf(
                DialogueBeat(
                    Speaker.MARCO,
                    "Okay, I'll admit it—the warm lights look incredible. Here... I pulled the pier fuel receipts. I wasn't even on the dock at 1 AM."
                ),
                DialogueBeat(
                    Speaker.MAYA,
                    "Wait... why is Deputy Mayor Vance's signature on a midnight boat rental? And why are you helping me now?",
                    choices = listOf(
                        DialogueChoice(
                            "Team up with Marco secretly",
                            Speaker.MARCO,
                            "Smart choice. Someone tried to frame my firm for the fire—let's catch them red-handed."
                        ),
                        DialogueChoice(
                            "Tell him you still don't trust him",
                            Speaker.MARCO,
                            "Fair enough. Watch the VIP tables tonight—you'll see who really wants this pier gone."
                        )
                    )
                )
            )
        ),
        RenovationTask(
            id = "task_4_bougainvillea",
            chapter = 2,
            chapterTitle = "The Rival's Alibi",
            title = "Plant Seaside Bougainvillea",
            subtitle = "Frame the stone facade in vibrant coastal blooms.",
            coinCost = 210,
            rewardGems = 15,
            rewardEnergy = 40,
            clueFound = "Hidden Recipe Ledger tucked behind a loose brick in the oven.",
            hotspotXFraction = 0.84f,
            hotspotYFraction = 0.32f,
            cutscene = listOf(
                DialogueBeat(
                    Speaker.MAYA,
                    "There's a hidden brass box behind the brick planter! Grandma's original harbor deed—and a secret co-ownership clause!"
                ),
                DialogueBeat(
                    Speaker.NARRATOR,
                    "The missing page proves the town cannot legally seize the pier as long as Harbor Bistro passes Friday's Grand Critic Inspection!"
                )
            )
        ),
        RenovationTask(
            id = "task_5_terrace_tables",
            chapter = 3,
            chapterTitle = "The Gala Showdown",
            title = "Set Luxury Espresso Terrace",
            subtitle = "Arrange sunlit waterfront tables for the Grand Reopening.",
            coinCost = 300,
            rewardGems = 20,
            rewardEnergy = 45,
            clueFound = "Intercepted Note: 'Cancel the seafood delivery before the critic arrives!'",
            hotspotXFraction = 0.58f,
            hotspotYFraction = 0.72f,
            cutscene = listOf(
                DialogueBeat(
                    Speaker.MARCO,
                    "Maya! Someone bribed the morning fish truck to turn back—and the Michelin critic is walking down the pier right now!"
                ),
                DialogueBeat(
                    Speaker.MAYA,
                    "Good thing my Dockside Ice Crate is stocked! Watch me turn their sabotage into a five-star triumph.",
                    choices = listOf(
                        DialogueChoice(
                            "Serve the Critic on the front deck",
                            Speaker.MARCO,
                            "Bold move—every journalist on the harbor is watching. Let's make history!"
                        ),
                        DialogueChoice(
                            "Invite Deputy Vance to watch",
                            Speaker.MARCO,
                            "Oh, the look on his face is going to be priceless!"
                        )
                    )
                )
            )
        ),
        RenovationTask(
            id = "task_6_grand_reopening",
            chapter = 3,
            chapterTitle = "Harbor Secrets Revealed",
            title = "Host the Sunset Grand Gala",
            subtitle = "Unveil the fully restored Harbor Bistro & expose the saboteur!",
            coinCost = 420,
            rewardGems = 35,
            rewardEnergy = 60,
            clueFound = "CASE SOLVED: Deputy Vance confessed when the cufflink & log matched!",
            hotspotXFraction = 0.25f,
            hotspotYFraction = 0.56f,
            cutscene = listOf(
                DialogueBeat(
                    Speaker.MAYA,
                    "Five-star review—AND the harbor police just matched the cufflink to Deputy Vance! Harbor Bistro is officially ours forever!"
                ),
                DialogueBeat(
                    Speaker.MARCO,
                    "You saved the pier, Chef. Now... care to share a Royal Cold Brew at sunset and plan our next coastal mystery?"
                )
            )
        )
    )

    val customerTemplates = listOf(
        Triple("Clara", "Food Critic", "Need something warm before sunset!"),
        Triple("Captain Leo", "Harbor Skipper", "Fresh off the boat and starving!"),
        Triple("Sofia", "Marina Stylist", "Make it photo-worthy, Maya!"),
        Triple("Marco", "Architect", "Keep the espresso flowing, Chef."),
        Triple("Nora", "Bakery Regular", "I heard the brick oven is back!"),
        Triple("Julian", "Yacht VIP", "Only the finest catch on the pier.")
    )
}
