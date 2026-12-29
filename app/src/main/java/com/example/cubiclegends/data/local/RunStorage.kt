package com.example.cubiclegends.data.local

import android.content.Context
import com.example.cubiclegends.data.source.EnemyPool
import com.example.cubiclegends.domain.model.BattlePhase
import com.example.cubiclegends.domain.model.BattleState
import com.example.cubiclegends.domain.model.Dice
import com.example.cubiclegends.domain.model.DiceType
import com.example.cubiclegends.domain.model.Enemy
import com.example.cubiclegends.domain.model.GameProgress
import com.example.cubiclegends.domain.model.Hero
import com.example.cubiclegends.domain.model.HeroClass
import com.example.cubiclegends.domain.model.PathChoice
import org.json.JSONArray
import org.json.JSONObject

data class SavedRun(
    val progress: GameProgress,
    val battle: BattleState?,
    val rewardPending: Boolean
)

/** Keeps the current run on the device as JSON in SharedPreferences. */
class RunStorage(context: Context) {

    private val prefs = context.getSharedPreferences("run_save", Context.MODE_PRIVATE)

    fun save(run: SavedRun) {
        val progress = run.progress
        val json = JSONObject()
            .put("hero", heroToJson(progress.hero))
            .put("depth", progress.depth)
            .put("maxDepth", progress.maxDepth)
            .put("path", JSONArray(progress.path.map { it.name }))
            .put("reward", run.rewardPending)
        run.battle?.let { json.put("battle", battleToJson(it)) }
        prefs.edit().putString(KEY, json.toString()).apply()
    }

    /** Null when there is no save or it cannot be read. */
    fun load(): SavedRun? {
        val text = prefs.getString(KEY, null) ?: return null
        return runCatching {
            val json = JSONObject(text)
            val path = json.getJSONArray("path")
            SavedRun(
                progress = GameProgress(
                    hero = heroFromJson(json.getJSONObject("hero")),
                    depth = json.getInt("depth"),
                    maxDepth = json.getInt("maxDepth"),
                    path = List(path.length()) { PathChoice.valueOf(path.getString(it)) }
                ),
                battle = json.optJSONObject("battle")?.let { battleFromJson(it) },
                rewardPending = json.getBoolean("reward")
            )
        }.getOrNull()
    }

    fun clear() = prefs.edit().remove(KEY).apply()

    private fun diceToJson(dice: List<Dice>) = JSONArray(
        dice.map {
            JSONObject()
                .put("id", it.id)
                .put("type", it.type.name)
                .put("value", it.value)
                .put("max", it.maxValue)
                .put("used", it.isUsed)
        }
    )

    private fun diceFromJson(array: JSONArray) = List(array.length()) {
        val die = array.getJSONObject(it)
        Dice(
            id = die.getString("id"),
            type = DiceType.valueOf(die.getString("type")),
            value = die.getInt("value"),
            maxValue = die.getInt("max"),
            isUsed = die.getBoolean("used")
        )
    }

    private fun heroToJson(hero: Hero) = JSONObject()
        .put("id", hero.id)
        .put("class", hero.heroClass.name)
        .put("maxHp", hero.maxHp)
        .put("hp", hero.currentHp)
        .put("energy", hero.energy)
        .put("maxEnergy", hero.maxEnergy)
        .put("block", hero.block)
        .put("deck", diceToJson(hero.deck))

    private fun heroFromJson(json: JSONObject) = Hero(
        id = json.getString("id"),
        heroClass = HeroClass.valueOf(json.getString("class")),
        maxHp = json.getInt("maxHp"),
        currentHp = json.getInt("hp"),
        energy = json.getInt("energy"),
        maxEnergy = json.getInt("maxEnergy"),
        block = json.getInt("block"),
        deck = diceFromJson(json.getJSONArray("deck"))
    )

    private fun enemyToJson(enemy: Enemy) = JSONObject()
        .put("id", enemy.id)
        .put("name", enemy.name)
        .put("hp", enemy.currentHp)
        .put("block", enemy.block)
        .put("bonus", enemy.attackBonus)
        .put("intent", enemy.intentIndex)

    // Max HP and moveset come from the template in EnemyPool
    private fun enemyFromJson(json: JSONObject): Enemy {
        val template = EnemyPool.byName(json.getString("name"))
        val index = json.getInt("intent")
        return template.copy(
            id = json.getString("id"),
            currentHp = json.getInt("hp"),
            block = json.getInt("block"),
            attackBonus = json.getInt("bonus"),
            intentIndex = index,
            currentIntent = template.moveset[index % template.moveset.size]
        )
    }

    private fun battleToJson(battle: BattleState) = JSONObject()
        .put("hero", heroToJson(battle.hero))
        .put("enemy", enemyToJson(battle.enemy))
        .put("draw", diceToJson(battle.drawPile))
        .put("discard", diceToJson(battle.discardPile))
        .put("hand", diceToJson(battle.hand))
        .put("selected", battle.selectedCount)
        .put("double", battle.pendingDouble)
        .put("phase", battle.phase.name)
        .put("turn", battle.turnNumber)
        .put("finished", battle.isFinished)
        .put("won", battle.playerWon)

    private fun battleFromJson(json: JSONObject) = BattleState(
        hero = heroFromJson(json.getJSONObject("hero")),
        enemy = enemyFromJson(json.getJSONObject("enemy")),
        drawPile = diceFromJson(json.getJSONArray("draw")),
        discardPile = diceFromJson(json.getJSONArray("discard")),
        hand = diceFromJson(json.getJSONArray("hand")),
        selectedCount = json.getInt("selected"),
        pendingDouble = json.getBoolean("double"),
        phase = BattlePhase.valueOf(json.getString("phase")),
        turnNumber = json.getInt("turn"),
        isFinished = json.getBoolean("finished"),
        playerWon = json.getBoolean("won")
    )

    private companion object {
        const val KEY = "run"
    }
}
