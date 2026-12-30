package com.konolin.idontknow.addons.leavinghome.domain

/** A room the collection puts things in. It is stored as its code, the name of the entry. */
enum class Room { KITCHEN, LIVING, BEDROOM, BATHROOM, HALL, OUTSIDE }

/** What kind of state a check item has (AC-27). */
enum class Kind { ON_OFF, OPEN, LOCKED, TEMPERATURE, DONE, WORDS }

/** The state a check item should be in. Which ones a [Kind] offers is [states]. */
enum class ItemState { OFF, ON, CLOSED, OPEN, LOCKED, UNLOCKED, TEMPERATURE, DONE, WORDS }

/** The states of a kind, the one picked first in front (AC-27). */
val Kind.states: List<ItemState>
    get() =
        when (this) {
            Kind.ON_OFF -> listOf(ItemState.OFF, ItemState.ON)
            Kind.OPEN -> listOf(ItemState.CLOSED, ItemState.OPEN)
            Kind.LOCKED -> listOf(ItemState.LOCKED, ItemState.UNLOCKED)
            Kind.TEMPERATURE -> listOf(ItemState.TEMPERATURE)
            Kind.DONE -> listOf(ItemState.DONE)
            Kind.WORDS -> listOf(ItemState.WORDS)
        }

/** What a ready-made thing to check has when it is added: the state it should be in and where it is. */
data class CheckDefaults(
    val kind: Kind,
    val state: ItemState,
    val room: Room? = null,
    val onlyWhenEmpty: Boolean = false,
    val temperature: Int? = null,
)

/**
 * The ready-made things of the collection, in its order (spec 004, Text of the collection). A thing without [check]
 * is something to take. The [code] is what is stored and also names the picture and the text key.
 */
enum class ReadyThing(
    val code: String,
    val check: CheckDefaults? = null,
    /** Whether the texts say "They're" of it. */
    val isSeveral: Boolean = false,
) {
    OVEN("oven", CheckDefaults(Kind.ON_OFF, ItemState.OFF, Room.KITCHEN)),
    HOB("hob", CheckDefaults(Kind.ON_OFF, ItemState.OFF, Room.KITCHEN)),
    GAS("gas", CheckDefaults(Kind.OPEN, ItemState.CLOSED, Room.KITCHEN)),
    COFFEE("coffee", CheckDefaults(Kind.ON_OFF, ItemState.OFF, Room.KITCHEN)),
    KETTLE("kettle", CheckDefaults(Kind.ON_OFF, ItemState.OFF, Room.KITCHEN)),
    TOASTER("toaster", CheckDefaults(Kind.ON_OFF, ItemState.OFF, Room.KITCHEN)),
    DISHWASHER("dishwasher", CheckDefaults(Kind.ON_OFF, ItemState.OFF, Room.KITCHEN)),
    FRIDGE("fridge", CheckDefaults(Kind.OPEN, ItemState.CLOSED, Room.KITCHEN)),
    WINDOW("window", CheckDefaults(Kind.OPEN, ItemState.CLOSED, onlyWhenEmpty = true)),
    BALCONY("balcony", CheckDefaults(Kind.OPEN, ItemState.CLOSED, Room.LIVING, onlyWhenEmpty = true)),
    FRONT("front", CheckDefaults(Kind.LOCKED, ItemState.LOCKED, Room.HALL, onlyWhenEmpty = true)),
    BACK("back", CheckDefaults(Kind.LOCKED, ItemState.LOCKED, onlyWhenEmpty = true)),
    GARAGE("garage", CheckDefaults(Kind.OPEN, ItemState.CLOSED, Room.OUTSIDE, onlyWhenEmpty = true)),
    GATE("gate", CheckDefaults(Kind.OPEN, ItemState.CLOSED, Room.OUTSIDE, onlyWhenEmpty = true)),
    BLINDS("blinds", CheckDefaults(Kind.OPEN, ItemState.CLOSED, onlyWhenEmpty = true), isSeveral = true),
    THERMOSTAT(
        "thermostat",
        CheckDefaults(Kind.TEMPERATURE, ItemState.TEMPERATURE, Room.LIVING, onlyWhenEmpty = true, temperature = 18),
    ),
    AC("ac", CheckDefaults(Kind.ON_OFF, ItemState.OFF, Room.LIVING, onlyWhenEmpty = true)),
    HEATER("heater", CheckDefaults(Kind.ON_OFF, ItemState.OFF)),
    FAN("fan", CheckDefaults(Kind.ON_OFF, ItemState.OFF, onlyWhenEmpty = true)),
    LIGHTS("lights", CheckDefaults(Kind.ON_OFF, ItemState.OFF, onlyWhenEmpty = true), isSeveral = true),
    IRON("iron", CheckDefaults(Kind.ON_OFF, ItemState.OFF)),
    STRAIGHTENER("straightener", CheckDefaults(Kind.ON_OFF, ItemState.OFF, Room.BATHROOM)),
    TV("tv", CheckDefaults(Kind.ON_OFF, ItemState.OFF, Room.LIVING, onlyWhenEmpty = true)),
    STRIP("strip", CheckDefaults(Kind.ON_OFF, ItemState.OFF, onlyWhenEmpty = true)),
    CANDLES("candles", CheckDefaults(Kind.ON_OFF, ItemState.OFF, Room.LIVING), isSeveral = true),
    TAP("tap", CheckDefaults(Kind.OPEN, ItemState.CLOSED), isSeveral = true),
    WASHER("washer", CheckDefaults(Kind.ON_OFF, ItemState.OFF, Room.BATHROOM)),
    MAIN("main", CheckDefaults(Kind.OPEN, ItemState.CLOSED, onlyWhenEmpty = true)),
    PET("pet", CheckDefaults(Kind.DONE, ItemState.DONE, onlyWhenEmpty = true)),
    BOWL("bowl", CheckDefaults(Kind.WORDS, ItemState.WORDS, onlyWhenEmpty = true)),
    PLANTS("plants", CheckDefaults(Kind.DONE, ItemState.DONE)),
    ALARM("alarm", CheckDefaults(Kind.ON_OFF, ItemState.ON, Room.HALL, onlyWhenEmpty = true)),
    KEYS("keys"),
    WALLET("wallet"),
    PHONE("phone"),
    CHARGER("charger"),
    MEDICINE("medicine"),
    UMBRELLA("umbrella"),
    ID("id"),
    HEADPHONES("headphones"),
    GLASSES("glasses"),
    BOTTLE("bottle"),
    LAPTOP("laptop"),
    LUNCH("lunch"),
    CARD("card"),
    BACKPACK("backpack"),
}

/** The one picture without a ready-made thing: a thing of the user's can have it. */
const val FISH_PICTURE = "fish"
