package dev1503.openhal4a.demo

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import dev1503.openhal4a.ArrayListColor
import dev1503.openhal4a.ArrayListItem
import dev1503.openhal4a.ArrayListMode
import dev1503.openhal4a.ArrayListRainbow
import dev1503.openhal4a.HorionArrayList

class MainActivity : AppCompatActivity() {

    private lateinit var arrayList: HorionArrayList

    private data class FeatureDef(val id: Int, val text: String, val keybind: String? = null, val mode: String? = null, val category: Int? = null
) {
        val item: ArrayListItem
            get() = ArrayListItem(text, keybind = keybind, modeText = mode, category = category ?: 0)
    }

    private val features = listOf(
        FeatureDef(1, "KillAura", "P", "Multi", 0),
        FeatureDef(3, "Velocity", category = 1),
        FeatureDef(4, "Reach", mode = "3.00 Blocks", category = 2),
        FeatureDef(5, "NoFall", "NUMPAD3", category = 1),
        FeatureDef(8, "AutoSprint", null, "Normal", category = 1),
        FeatureDef(9, "1503Dev", "OpenHAL4a", "v1.0.1", category = 0),
        FeatureDef(10, "OpenSourceCode", "according to", "LGPL-v2.1", category = 0)
    )
    private val presentIds = HashSet<Int>()
    private val featureButtons = HashMap<Int, MaterialButton>()

    private val customColors = intArrayOf(
        Color.WHITE,
        Color.rgb(255, 45, 85),
        Color.rgb(255, 159, 28),
        Color.rgb(255, 214, 10),
        Color.rgb(48, 209, 88),
        Color.rgb(0, 199, 190),
        Color.rgb(10, 132, 255),
        Color.rgb(175, 82, 222)
    )

    private val bgColors = intArrayOf(
        0x00000000.toInt(),
        0x33000000.toInt(),
        0x66000000.toInt(),
        0x99000000.toInt(),
        0xCC000000.toInt(),
        0xFF000000.toInt(),
        0x99CC2020.toInt(),
        0x9920CC20.toInt(),
        0x992020CC.toInt()
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        arrayList = findViewById(R.id.arraylist)
        setupAnimationControls()
        setupTextSizeControls()
        setupBorderThicknessControls()
        setupCornerRadiusControls()
        setupPaddingControls()
        setupFontControls()

        setupModeControls()
        setupColorControls()
        setupRainbowControls()
        setupGravityControls()
        setupColorRows()
        setupCategoryColors()
        setupFeatureButtons()

        arrayList.post { setupFeatureList() }
    }

    private fun setupPaddingControls() {
        val slider = findViewById<SeekBar>(R.id.paddingSlider)
        val valueView = findViewById<TextView>(R.id.paddingValue)
        slider.progress = 60
        arrayList.rowPadding = 6f
        valueView.text = "6.0"
        slider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val value = progress * 0.1f
                arrayList.rowPadding = value
                valueView.text = String.format("%.1f", value)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}

            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun setupCornerRadiusControls() {
        val slider = findViewById<SeekBar>(R.id.cornerRadiusSlider)
        val valueView = findViewById<TextView>(R.id.cornerRadiusValue)
        slider.progress = 40
        arrayList.cornerRadius = 4f
        valueView.text = "4.0"
        slider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val value = progress * 0.1f
                arrayList.cornerRadius = value
                valueView.text = String.format("%.1f", value)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}

            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun setupFontControls() {
        val group = findViewById<RadioGroup>(R.id.fontGroup)
        group.check(R.id.fontSans)
        group.setOnCheckedChangeListener { _, checkedId ->
            arrayList.font = when (checkedId) {
                R.id.fontSerif -> Typeface.SERIF
                R.id.fontMono -> Typeface.MONOSPACE
                R.id.fontCondensed -> Typeface.create("sans-serif-condensed", Typeface.NORMAL)
                else -> Typeface.DEFAULT
            }
        }
    }

    private fun setupTextSizeControls() {
        val slider = findViewById<SeekBar>(R.id.textSizeSlider)
        val valueView = findViewById<TextView>(R.id.textSizeValue)
        slider.progress = 60
        arrayList.textSize = 14f
        valueView.text = "14.0"
        slider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val value = 8f + progress * 0.1f
                arrayList.textSize = value
                valueView.text = String.format("%.1f", value)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}

            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun setupBorderThicknessControls() {
        val slider = findViewById<SeekBar>(R.id.borderThicknessSlider)
        val valueView = findViewById<TextView>(R.id.borderThicknessValue)
        slider.progress = 18
        arrayList.borderThickness = 1.4f
        valueView.text = "1.4"
        slider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val value = 0.5f + progress * 0.05f
                arrayList.borderThickness = value
                valueView.text = String.format("%.1f", value)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}

            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun setupCategoryColors() {
        val colors = intArrayOf(
            0xFFFF6B6B.toInt(),
            0xFF4D96FF.toInt(),
            0xFF6BCB77.toInt()
        )
        for ((category, color) in colors.withIndex()) {
            arrayList.setCategoryColor(category, color)
        }
    }

    private fun setupFeatureList() {
        for (def in features) {
            arrayList.setItem(def.id, def.item)
        }
        presentIds.addAll(features.map { it.id })
        updateFeatureButtons()
    }

    private fun setupFeatureButtons() {
        val row = findViewById<LinearLayout>(R.id.featureRow)
        for (def in features.filter { it.id in setOf(1, 2, 5, 7) }) {
            val button = MaterialButton(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                    setMargins(0, 0, dp(8), 0)
                }
                isAllCaps = false
                setOnClickListener { toggleFeature(def) }
            }
            featureButtons[def.id] = button
            row.addView(button)
        }
        updateFeatureButtons()
    }

    private fun toggleFeature(def: FeatureDef) {
        if (presentIds.contains(def.id)) {
            arrayList.removeItem(def.id)
            presentIds.remove(def.id)
        } else {
            arrayList.setItem(def.id, def.item)
            presentIds.add(def.id)
        }
        updateFeatureButtons()
    }

    private fun updateFeatureButtons() {
        for ((id, button) in featureButtons) {
            val def = features.first { it.id == id }
            val present = presentIds.contains(id)
            button.text = if (present) "✓ ${def.text}" else "+ ${def.text}"
            button.strokeWidth = dp(1)
            button.strokeColor = ColorStateList.valueOf(0xFFFFFFFF.toInt())
            button.setTextColor(0xFFFFFFFF.toInt())
            button.backgroundTintList = ColorStateList.valueOf(
                if (present) 0xFF4CAF50.toInt() else 0x00000000.toInt()
            )
        }
    }

    private fun setupAnimationControls() {
        val closingSwitch = findViewById<com.google.android.material.switchmaterial.SwitchMaterial>(R.id.closingAnimSwitch)
        closingSwitch.isChecked = true
        arrayList.itemClosingAnimationEnabled = true
        closingSwitch.setOnCheckedChangeListener { _, checked ->
            arrayList.itemClosingAnimationEnabled = checked
        }

        val gravitySwitch = findViewById<com.google.android.material.switchmaterial.SwitchMaterial>(R.id.gravityAnimSwitch)
        gravitySwitch.isChecked = true
        arrayList.gravityChangingAnimationEnabled = true
        gravitySwitch.setOnCheckedChangeListener { _, checked ->
            arrayList.gravityChangingAnimationEnabled = checked
        }

        val keybindsSwitch = findViewById<com.google.android.material.switchmaterial.SwitchMaterial>(R.id.showKeybindsSwitch)
        keybindsSwitch.isChecked = true
        arrayList.showKeybinds = true
        keybindsSwitch.setOnCheckedChangeListener { _, checked ->
            arrayList.showKeybinds = checked
        }

        val modesSwitch = findViewById<com.google.android.material.switchmaterial.SwitchMaterial>(R.id.showModesSwitch)
        modesSwitch.isChecked = true
        arrayList.showModes = true
        modesSwitch.setOnCheckedChangeListener { _, checked ->
            arrayList.showModes = checked
        }

        val touchSwitch = findViewById<com.google.android.material.switchmaterial.SwitchMaterial>(R.id.touchModelSwitch)
        touchSwitch.isChecked = false
        arrayList.touchModelEnabled = false
        touchSwitch.setOnCheckedChangeListener { _, checked ->
            arrayList.touchModelEnabled = checked
        }

        val shadowSwitch = findViewById<com.google.android.material.switchmaterial.SwitchMaterial>(R.id.textShadowSwitch)
        shadowSwitch.isChecked = true
        arrayList.textShadowEnabled = true
        shadowSwitch.setOnCheckedChangeListener { _, checked ->
            arrayList.textShadowEnabled = checked
        }
    }

    private fun setupModeControls() {
        val group = findViewById<RadioGroup>(R.id.modeGroup)
        group.check(R.id.modeOutline)
        group.setOnCheckedChangeListener { _, checkedId ->
            arrayList.mode = when (checkedId) {
                R.id.modeNone -> ArrayListMode.NONE
                R.id.modeEdge -> ArrayListMode.EDGE_LINE
                R.id.modeRounded -> ArrayListMode.ROUNDED
                else -> ArrayListMode.OUTLINE
            }
        }
    }

    private fun setupColorControls() {
        val group = findViewById<RadioGroup>(R.id.colorGroup)
        group.check(R.id.colorRainbow)
        group.setOnCheckedChangeListener { _, checkedId ->
            arrayList.color = when (checkedId) {
                R.id.colorCategorized -> ArrayListColor.CATEGORIZED
                R.id.colorCustom -> ArrayListColor.CUSTOM
                else -> ArrayListColor.RAINBOW
            }
        }
    }

    private fun setupRainbowControls() {
        val group = findViewById<RadioGroup>(R.id.rainbowGroup)
        group.check(R.id.rainbowPastel)
        group.setOnCheckedChangeListener { _, checkedId ->
            arrayList.rainbow =
                if (checkedId == R.id.rainbowSaturated) ArrayListRainbow.SATURATED else ArrayListRainbow.PASTEL
        }
    }

    private fun setupGravityControls() {
        val hGroup = findViewById<RadioGroup>(R.id.gravityHGroup)
        val vGroup = findViewById<RadioGroup>(R.id.gravityVGroup)
        hGroup.check(R.id.gravityRight)
        vGroup.check(R.id.gravityTop)

        fun update() {
            val h = if (hGroup.checkedRadioButtonId == R.id.gravityRight) Gravity.RIGHT else Gravity.LEFT
            val v = if (vGroup.checkedRadioButtonId == R.id.gravityBottom) Gravity.BOTTOM else Gravity.TOP
            arrayList.gravity = h or v
        }

        hGroup.setOnCheckedChangeListener { _, _ -> update() }
        vGroup.setOnCheckedChangeListener { _, _ -> update() }
        update()
    }

    private fun setupColorRows() {
        val customRow = findViewById<LinearLayout>(R.id.customColorRow)
        addSwatches(customRow, customColors, selectedIndex = 0) { color ->
            arrayList.customColor = color
        }

        val bgRow = findViewById<LinearLayout>(R.id.bgColorRow)
        addSwatches(bgRow, bgColors, selectedIndex = 3) { color ->
            arrayList.backgroundColor = color
        }
    }

    private fun addSwatches(
        row: LinearLayout,
        colors: IntArray,
        selectedIndex: Int,
        onClick: (Int) -> Unit
    ) {
        val size = dp(36)
        val spacing = dp(8)
        for ((index, color) in colors.withIndex()) {
            val swatch = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(size, size).apply {
                    setMargins(0, 0, spacing, 0)
                }
                isClickable = true
                background = makeSwatchDrawable(color, index == selectedIndex)
                setOnClickListener {
                    for (child in 0 until row.childCount) {
                        row.getChildAt(child).background = makeSwatchDrawable(colors[child], child == index)
                    }
                    onClick(color)
                }
            }
            row.addView(swatch)
        }
    }

    private fun makeSwatchDrawable(color: Int, selected: Boolean): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(color)
            setStroke(dp(if (selected) 3 else 1), if (selected) Color.WHITE else 0x66FFFFFF.toInt())
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
