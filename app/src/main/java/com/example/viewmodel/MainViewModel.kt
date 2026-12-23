package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.Character3DGenerator
import com.example.ai.Style3DPreset
import com.example.ai.Transform3DState
import com.example.audio.SoundEffectsManager
import com.example.audio.VoiceRepeater
import com.example.data.AppDatabase
import com.example.data.CharacterProfileEntity
import com.example.data.GameProgressEntity
import com.example.data.GameRepository
import com.example.data.PhotoStorageHelper
import com.example.model.CharacterEmotion
import com.example.model.FoodType
import com.example.model.GameParticle
import com.example.model.MiniGameType
import com.example.model.ParticleType
import com.example.model.PitchMode
import com.example.model.RenderMode
import com.example.model.Room
import com.example.model.WardrobeItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameRepository(AppDatabase.getInstance(application).appDao())
    private val generator3D = Character3DGenerator()
    val sfx = SoundEffectsManager()
    private val voiceRepeater = VoiceRepeater()

    val characters: StateFlow<List<CharacterProfileEntity>> = repository.characters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val progress: StateFlow<GameProgressEntity> = repository.progress
        .let { flow ->
            val out = MutableStateFlow(GameProgressEntity(languageCode = "en"))
            viewModelScope.launch {
                flow.collect { entity ->
                    if (entity != null) {
                        out.value = entity
                        sfx.enabled = entity.soundEnabled
                    }
                }
            }
            out.asStateFlow()
        }

    val unlockedItemIds: StateFlow<Set<String>> = repository.unlockedItemIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    private val _transform3DState = MutableStateFlow<Transform3DState>(Transform3DState.Idle)
    val transform3DState: StateFlow<Transform3DState> = _transform3DState.asStateFlow()

    private val _currentRoom = MutableStateFlow(Room.LIVING)
    val currentRoom: StateFlow<Room> = _currentRoom.asStateFlow()

    private val _emotion = MutableStateFlow(CharacterEmotion.IDLE)
    val emotion: StateFlow<CharacterEmotion> = _emotion.asStateFlow()

    private val _handWaveSide = MutableStateFlow(0) // -1 left hand, 1 right hand, 0 default
    val handWaveSide: StateFlow<Int> = _handWaveSide.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _voiceAmplitude = MutableStateFlow(0f)
    val voiceAmplitude: StateFlow<Float> = _voiceAmplitude.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _soapLevel = MutableStateFlow(0f)
    val soapLevel: StateFlow<Float> = _soapLevel.asStateFlow()

    private val _isShowering = MutableStateFlow(false)
    val isShowering: StateFlow<Boolean> = _isShowering.asStateFlow()

    private val _isLampOff = MutableStateFlow(false)
    val isLampOff: StateFlow<Boolean> = _isLampOff.asStateFlow()

    private val _particles = MutableStateFlow<List<GameParticle>>(emptyList())
    val particles: StateFlow<List<GameParticle>> = _particles.asStateFlow()

    private val _showStudio = MutableStateFlow(false)
    val showStudio: StateFlow<Boolean> = _showStudio.asStateFlow()

    private val _showWardrobe = MutableStateFlow(false)
    val showWardrobe: StateFlow<Boolean> = _showWardrobe.asStateFlow()

    private val _activeMiniGame = MutableStateFlow<MiniGameType?>(null)
    val activeMiniGame: StateFlow<MiniGameType?> = _activeMiniGame.asStateFlow()

    private var emotionResetJob: Job? = null
    private var bannerResetJob: Job? = null
    private var particleIdCounter = 0L

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        viewModelScope.launch {
            while (true) {
                if (_particles.value.isNotEmpty()) {
                    val updated = _particles.value.mapNotNull { p ->
                        val nextLife = p.life - 0.032f
                        if (nextLife <= 0f) null
                        else p.copy(
                            x = p.x + p.vx,
                            y = p.y + p.vy,
                            vy = when (p.type) {
                                ParticleType.CRUMB, ParticleType.COIN, ParticleType.WATER_DROP -> p.vy + 0.002f
                                else -> p.vy - 0.0005f
                            },
                            alpha = nextLife.coerceIn(0f, 1f),
                            life = nextLife
                        )
                    }
                    _particles.value = updated
                }
                delay(32)
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(14_000)
                val p = progress.value
                val next = if (_isLampOff.value && _currentRoom.value == Room.BEDROOM) {
                    p.copy(energy = (p.energy + 6).coerceAtMost(100))
                } else {
                    p.copy(
                        hunger = (p.hunger - 1).coerceAtLeast(15),
                        hygiene = (p.hygiene - 1).coerceAtLeast(15),
                        energy = (p.energy - 1).coerceAtLeast(15),
                        happiness = (p.happiness - 1).coerceAtLeast(20),
                        toilet = (p.toilet - 1).coerceAtLeast(15)
                    )
                }
                repository.saveProgress(next)
            }
        }
    }

    // === AI Photo-to-3D Transformation (Firebase AI Logic) ===

    fun generateAi3DFromPhoto(sourcePhotoPath: String, style: Style3DPreset) {
        if (_transform3DState.value is Transform3DState.Loading) return
        _transform3DState.value = Transform3DState.Loading(style.label)
        viewModelScope.launch {
            val result = generator3D.transformPhotoTo3D(
                context = getApplication(),
                sourcePhotoPath = sourcePhotoPath,
                style = style
            )
            result.onSuccess { savedPath ->
                sfx.playLevelUp()
                _transform3DState.value = Transform3DState.Success(savedPath)
            }.onFailure { err ->
                _transform3DState.value = Transform3DState.Error(
                    err.message ?: "Failed to transform photo into 3D character."
                )
            }
        }
    }

    fun resetTransform3DState() {
        _transform3DState.value = Transform3DState.Idle
    }

    fun selectRoom(room: Room) {
        sfx.playButtonTap()
        _currentRoom.value = room
        _activeMiniGame.value = null
        if (room != Room.BEDROOM && _isLampOff.value) {
            _isLampOff.value = false
            _emotion.value = CharacterEmotion.IDLE
        } else if (room == Room.BEDROOM && _isLampOff.value) {
            _emotion.value = CharacterEmotion.SLEEPING
        }
        if (room != Room.BATHROOM) {
            _isShowering.value = false
        }
    }

    fun openStudio() {
        sfx.playButtonTap()
        _transform3DState.value = Transform3DState.Idle
        _showStudio.value = true
    }

    fun closeStudio() {
        _showStudio.value = false
    }

    fun openWardrobe() {
        sfx.playButtonTap()
        _showWardrobe.value = true
    }

    fun closeWardrobe() {
        _showWardrobe.value = false
    }

    fun launchMiniGame(type: MiniGameType) {
        sfx.playPop()
        _activeMiniGame.value = type
    }

    fun closeMiniGame() {
        sfx.playButtonTap()
        _activeMiniGame.value = null
    }

    fun toggleLanguage() {
        sfx.playButtonTap()
        val p = progress.value
        val next = p.copy(languageCode = if (p.languageCode == "en") "ur" else "en")
        saveProgressAsync(next)
    }

    fun toggleSound() {
        val p = progress.value
        val next = p.copy(soundEnabled = !p.soundEnabled)
        sfx.enabled = next.soundEnabled
        if (next.soundEnabled) sfx.playButtonTap()
        saveProgressAsync(next)
    }

    fun setPitchMode(mode: PitchMode) {
        sfx.playPop()
        saveProgressAsync(progress.value.copy(pitchMode = mode.name))
    }

    fun onTapHead() {
        if (_isListening.value || _isSpeaking.value) return
        if (_isLampOff.value && _currentRoom.value == Room.BEDROOM) {
            toggleLamp()
            return
        }
        sfx.playBonk()
        setTemporaryEmotion(CharacterEmotion.DIZZY, 1700)
        spawnParticles(ParticleType.STAR, 0.5f, 0.24f, 8)
        updateStats(happinessDelta = 2, coinDelta = 1, xpDelta = 3)
    }

    fun onTapBelly() {
        if (_isListening.value || _isSpeaking.value) return
        sfx.playGiggle()
        setTemporaryEmotion(CharacterEmotion.GIGGLING, 1500)
        spawnParticles(ParticleType.HEART, 0.5f, 0.50f, 6)
        updateStats(happinessDelta = 6, coinDelta = 2, xpDelta = 4)
    }

    fun onTapFeet() {
        if (_isListening.value || _isSpeaking.value) return
        sfx.playJump()
        setTemporaryEmotion(CharacterEmotion.SURPRISED, 950)
        spawnParticles(ParticleType.SPARKLE, 0.5f, 0.78f, 8)
        updateStats(happinessDelta = 3, coinDelta = 1, xpDelta = 2)
    }

    fun onDoubleTap() {
        sfx.playLevelUp()
        setTemporaryEmotion(CharacterEmotion.CELEBRATE, 1600)
        spawnParticles(ParticleType.COIN, 0.5f, 0.42f, 10)
        spawnParticles(ParticleType.STAR, 0.5f, 0.35f, 8)
        updateStats(happinessDelta = 10, coinDelta = 5, xpDelta = 8)
    }

    fun onPetHead() {
        if (_emotion.value == CharacterEmotion.HAPPY) return
        sfx.playPop()
        setTemporaryEmotion(CharacterEmotion.HAPPY, 1200)
        spawnParticles(ParticleType.HEART, 0.5f, 0.26f, 4)
        updateStats(happinessDelta = 4, xpDelta = 2)
    }

    fun onTapHand(side: Int) {
        if (_isListening.value || _isSpeaking.value) return
        sfx.playGiggle()
        _handWaveSide.value = side
        setTemporaryEmotion(CharacterEmotion.WAVE, 1500)
        val px = if (side < 0) 0.22f else 0.78f
        spawnParticles(ParticleType.SPARKLE, px, 0.48f, 7)
        updateStats(happinessDelta = 4, coinDelta = 1, xpDelta = 3)
    }

    fun triggerActionWave() {
        sfx.playGiggle()
        _handWaveSide.value = 1
        setTemporaryEmotion(CharacterEmotion.WAVE, 1500)
        spawnParticles(ParticleType.SPARKLE, 0.74f, 0.42f, 7)
        updateStats(happinessDelta = 4, coinDelta = 1, xpDelta = 3)
    }

    fun triggerActionPrank() {
        sfx.playWhoopee()
        setTemporaryEmotion(CharacterEmotion.PRANK, 1600)
        spawnParticles(ParticleType.CLOUD_PUFF, 0.5f, 0.76f, 10)
        updateStats(happinessDelta = 5, coinDelta = 2, xpDelta = 4)
    }

    fun triggerActionSneeze() {
        sfx.playSneeze()
        setTemporaryEmotion(CharacterEmotion.SURPRISED, 1100)
        spawnParticles(ParticleType.WATER_DROP, 0.5f, 0.38f, 12)
        updateStats(happinessDelta = 3, xpDelta = 2)
    }

    fun triggerActionDance() {
        sfx.playLevelUp()
        setTemporaryEmotion(CharacterEmotion.CELEBRATE, 2200)
        spawnParticles(ParticleType.NOTE, 0.5f, 0.35f, 10)
        spawnParticles(ParticleType.STAR, 0.5f, 0.45f, 8)
        updateStats(happinessDelta = 8, energyDelta = -2, coinDelta = 3, xpDelta = 6)
    }

    fun startVoiceListening() {
        if (_isSpeaking.value) return
        if (_isListening.value) {
            stopVoiceListening()
            return
        }
        _isListening.value = true
        _emotion.value = CharacterEmotion.LISTENING
        voiceRepeater.startRecording(
            onAmplitude = { amp -> _voiceAmplitude.value = amp },
            onFinished = { pcm ->
                _isListening.value = false
                if (pcm.size > 2000) {
                    val pitch = runCatching { PitchMode.valueOf(progress.value.pitchMode) }
                        .getOrDefault(PitchMode.TOM)
                    _isSpeaking.value = true
                    _emotion.value = CharacterEmotion.TALKING
                    spawnParticles(ParticleType.NOTE, 0.5f, 0.30f, 5)
                    updateStats(happinessDelta = 5, coinDelta = 2, xpDelta = 4)
                    voiceRepeater.playPitchShifted(
                        pcmData = pcm,
                        pitchFactor = pitch.factor,
                        onAmplitude = { amp -> _voiceAmplitude.value = amp },
                        onComplete = {
                            _isSpeaking.value = false
                            _voiceAmplitude.value = 0f
                            _emotion.value = CharacterEmotion.IDLE
                        }
                    )
                } else {
                    _emotion.value = CharacterEmotion.IDLE
                }
            },
            onError = {
                _isListening.value = false
                _isSpeaking.value = false
                _emotion.value = CharacterEmotion.IDLE
            }
        )
    }

    fun stopVoiceListening() {
        voiceRepeater.stopRecording()
    }

    fun feedFood(food: FoodType, fullMsg: String, spicyMsg: String, freezeMsg: String, needCoinsMsg: String) {
        val p = progress.value
        if (food.cost > 0 && p.coins < food.cost) {
            showBanner(needCoinsMsg)
            return
        }
        if (food != FoodType.CHILI && p.hunger >= 98) {
            sfx.playBurp()
            setTemporaryEmotion(CharacterEmotion.FULL, 1300)
            showBanner(fullMsg)
            return
        }
        when (food) {
            FoodType.CHILI -> {
                sfx.playSpicy()
                setTemporaryEmotion(CharacterEmotion.SPICY, 1900)
                spawnParticles(ParticleType.FIRE, 0.5f, 0.38f, 14)
                showBanner(spicyMsg)
            }
            FoodType.ICE_CREAM -> {
                sfx.playCrunch()
                setTemporaryEmotion(CharacterEmotion.FREEZING, 1700)
                spawnParticles(ParticleType.SNOW, 0.5f, 0.36f, 12)
                showBanner(freezeMsg)
            }
            else -> {
                sfx.playCrunch()
                setTemporaryEmotion(CharacterEmotion.EATING, 1400)
                spawnParticles(ParticleType.CRUMB, 0.5f, 0.42f, 9)
            }
        }
        updateStats(
            hungerDelta = food.hungerGain,
            coinDelta = food.coinReward - food.cost,
            happinessDelta = 4,
            xpDelta = 6
        )
    }

    fun scrubSoap(nx: Float, ny: Float) {
        _soapLevel.value = (_soapLevel.value + 0.035f).coerceAtMost(1f)
        if (Random.nextFloat() < 0.34f) {
            sfx.playBubble()
            spawnParticles(ParticleType.BUBBLE, nx, ny, 2)
        }
        setTemporaryEmotion(CharacterEmotion.HAPPY, 900)
        if (_soapLevel.value >= 0.9f) {
            updateStats(hygieneDelta = 2, xpDelta = 1)
        }
    }

    fun toggleShower(cleanMsg: String) {
        val next = !_isShowering.value
        _isShowering.value = next
        if (next) {
            sfx.playShower()
            _emotion.value = CharacterEmotion.SHOWERING
            viewModelScope.launch {
                repeat(14) {
                    if (!_isShowering.value) return@launch
                    _soapLevel.value = (_soapLevel.value - 0.09f).coerceAtLeast(0f)
                    spawnParticles(ParticleType.WATER_DROP, Random.nextFloat() * 0.5f + 0.25f, 0.18f, 3)
                    delay(180)
                }
                _isShowering.value = false
                _soapLevel.value = 0f
                setTemporaryEmotion(CharacterEmotion.HAPPY, 1400)
                spawnParticles(ParticleType.SPARKLE, 0.5f, 0.42f, 10)
                updateStats(hygieneDelta = 100, coinDelta = 6, xpDelta = 10)
                showBanner(cleanMsg)
            }
        } else {
            _emotion.value = CharacterEmotion.IDLE
        }
    }

    fun useToilet(cleanMsg: String) {
        sfx.playFlush()
        setTemporaryEmotion(CharacterEmotion.TOILET, 1600)
        spawnParticles(ParticleType.WATER_DROP, 0.5f, 0.65f, 10)
        updateStats(toiletDelta = 100, hygieneDelta = -4, coinDelta = 5, xpDelta = 8)
        showBanner(cleanMsg)
    }

    fun useToothbrush() {
        sfx.playBubble()
        setTemporaryEmotion(CharacterEmotion.HAPPY, 1300)
        spawnParticles(ParticleType.SPARKLE, 0.5f, 0.36f, 10)
        updateStats(hygieneDelta = 18, happinessDelta = 5, coinDelta = 3, xpDelta = 5)
    }

    fun toggleLamp(sleepMsg: String = "", wakeMsg: String = "") {
        val off = !_isLampOff.value
        _isLampOff.value = off
        sfx.playButtonTap()
        if (off) {
            _emotion.value = CharacterEmotion.SLEEPING
            if (sleepMsg.isNotEmpty()) showBanner(sleepMsg)
            viewModelScope.launch {
                while (_isLampOff.value && _currentRoom.value == Room.BEDROOM) {
                    spawnParticles(ParticleType.ZZZ, 0.62f, 0.26f, 1)
                    updateStats(energyDelta = 4)
                    delay(1800)
                }
            }
        } else {
            setTemporaryEmotion(CharacterEmotion.WAVE, 1200)
            if (wakeMsg.isNotEmpty()) showBanner(wakeMsg)
        }
    }

    fun saveCharacter(character: CharacterProfileEntity, makeActive: Boolean = true, savedToast: String = "") {
        viewModelScope.launch {
            val savedId = repository.saveCharacter(character)
            if (makeActive) {
                repository.setActiveCharacter(savedId)
            }
            sfx.playCoin()
            spawnParticles(ParticleType.STAR, 0.5f, 0.4f, 10)
            if (savedToast.isNotEmpty()) showBanner(savedToast)
        }
    }

    fun activateCharacter(id: Int) {
        viewModelScope.launch {
            repository.setActiveCharacter(id)
            sfx.playPop()
            setTemporaryEmotion(CharacterEmotion.WAVE, 1200)
            spawnParticles(ParticleType.SPARKLE, 0.5f, 0.42f, 10)
        }
    }

    fun deleteCharacter(character: CharacterProfileEntity) {
        viewModelScope.launch {
            if (characters.value.size > 1) {
                repository.deleteCharacter(character)
                val remaining = characters.value.firstOrNull { it.id != character.id }
                if (character.isActive && remaining != null) {
                    repository.setActiveCharacter(remaining.id)
                }
            }
        }
    }

    suspend fun importPhoto(uri: Uri): String? {
        return PhotoStorageHelper.copyPhotoToInternalStorage(getApplication(), uri)
    }

    fun equipOrBuyItem(
        item: WardrobeItem,
        activeChar: CharacterProfileEntity,
        needCoinsMsg: String
    ) {
        val unlocked = unlockedItemIds.value.contains(item.id)
        if (!unlocked) {
            if (progress.value.coins < item.price) {
                showBanner(needCoinsMsg)
                return
            }
            viewModelScope.launch {
                repository.unlockItem(item.id)
                saveProgressAsync(progress.value.copy(coins = progress.value.coins - item.price))
                sfx.playLevelUp()
                applyItemToCharacter(item, activeChar)
            }
        } else {
            sfx.playPop()
            applyItemToCharacter(item, activeChar)
        }
    }

    private fun applyItemToCharacter(item: WardrobeItem, activeChar: CharacterProfileEntity) {
        val updated = when (item.category) {
            com.example.model.WardrobeCategory.OUTFIT -> activeChar.copy(outfitId = item.id)
            com.example.model.WardrobeCategory.HAT -> activeChar.copy(hatId = item.id)
            com.example.model.WardrobeCategory.GLASSES -> activeChar.copy(glassesId = item.id)
            com.example.model.WardrobeCategory.NECKWEAR -> activeChar.copy(neckwearId = item.id)
        }
        viewModelScope.launch { repository.saveCharacter(updated) }
        spawnParticles(ParticleType.SPARKLE, 0.5f, 0.45f, 6)
    }

    fun updateActiveOutfitColor(activeChar: CharacterProfileEntity, colorHex: Long) {
        sfx.playButtonTap()
        viewModelScope.launch {
            repository.saveCharacter(activeChar.copy(outfitColorHex = colorHex))
        }
    }

    fun recordMiniGameResult(type: MiniGameType, score: Int, coinsEarned: Int) {
        val p = progress.value
        val next = when (type) {
            MiniGameType.CATCH_SNACKS -> p.copy(
                highScoreCatch = maxOf(p.highScoreCatch, score),
                coins = p.coins + coinsEarned,
                happiness = (p.happiness + 14).coerceAtMost(100),
                energy = (p.energy - 6).coerceAtLeast(15)
            )
            MiniGameType.BUBBLE_POP -> p.copy(
                highScoreBubble = maxOf(p.highScoreBubble, score),
                coins = p.coins + coinsEarned,
                happiness = (p.happiness + 12).coerceAtMost(100),
                energy = (p.energy - 5).coerceAtLeast(15)
            )
            MiniGameType.HOP_JUMP -> p.copy(
                highScoreHop = maxOf(p.highScoreHop, score),
                coins = p.coins + coinsEarned,
                happiness = (p.happiness + 15).coerceAtMost(100),
                energy = (p.energy - 7).coerceAtLeast(15)
            )
        }
        sfx.playLevelUp()
        saveProgressAsync(next)
    }

    fun showBanner(msg: String) {
        _statusBanner.value = msg
        bannerResetJob?.cancel()
        bannerResetJob = viewModelScope.launch {
            delay(2200)
            _statusBanner.value = null
        }
    }

    private fun setTemporaryEmotion(target: CharacterEmotion, durationMs: Long) {
        _emotion.value = target
        emotionResetJob?.cancel()
        emotionResetJob = viewModelScope.launch {
            delay(durationMs)
            if (!_isListening.value && !_isSpeaking.value && !_isShowering.value) {
                _emotion.value = if (_isLampOff.value && _currentRoom.value == Room.BEDROOM) {
                    CharacterEmotion.SLEEPING
                } else {
                    CharacterEmotion.IDLE
                }
            }
        }
    }

    private fun spawnParticles(type: ParticleType, originX: Float, originY: Float, count: Int) {
        val added = List(count) {
            GameParticle(
                id = ++particleIdCounter,
                type = type,
                x = originX + (Random.nextFloat() - 0.5f) * 0.16f,
                y = originY + (Random.nextFloat() - 0.5f) * 0.12f,
                vx = (Random.nextFloat() - 0.5f) * 0.020f,
                vy = -0.014f - Random.nextFloat() * 0.018f,
                size = 12f + Random.nextFloat() * 14f
            )
        }
        _particles.value = (_particles.value + added).takeLast(78)
    }

    private fun updateStats(
        hungerDelta: Int = 0,
        hygieneDelta: Int = 0,
        energyDelta: Int = 0,
        happinessDelta: Int = 0,
        toiletDelta: Int = 0,
        coinDelta: Int = 0,
        xpDelta: Int = 0
    ) {
        val p = progress.value
        val newXp = p.xp + xpDelta
        val neededXp = p.level * 100
        val leveledUp = newXp >= neededXp
        val next = p.copy(
            hunger = (p.hunger + hungerDelta).coerceIn(10, 100),
            hygiene = (p.hygiene + hygieneDelta).coerceIn(10, 100),
            energy = (p.energy + energyDelta).coerceIn(10, 100),
            happiness = (p.happiness + happinessDelta).coerceIn(10, 100),
            toilet = (p.toilet + toiletDelta).coerceIn(10, 100),
            coins = (p.coins + coinDelta + if (leveledUp) 30 else 0).coerceAtLeast(0),
            xp = if (leveledUp) newXp - neededXp else newXp,
            level = if (leveledUp) p.level + 1 else p.level,
            lastUpdatedMs = System.currentTimeMillis()
        )
        if (leveledUp) {
            sfx.playLevelUp()
            spawnParticles(ParticleType.STAR, 0.5f, 0.32f, 14)
        }
        saveProgressAsync(next)
    }

    private fun saveProgressAsync(progress: GameProgressEntity) {
        viewModelScope.launch {
            repository.saveProgress(progress)
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceRepeater.stopAll()
    }
}
