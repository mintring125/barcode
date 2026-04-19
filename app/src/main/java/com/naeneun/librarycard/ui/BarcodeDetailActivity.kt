package com.naeneun.librarycard.ui

import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import com.naeneun.librarycard.R
import com.naeneun.librarycard.databinding.ActivityBarcodeDetailBinding
import com.naeneun.librarycard.util.BarcodeBitmapFactory
import com.naeneun.librarycard.util.CardColorPalette

class BarcodeDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBarcodeDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBarcodeDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.topAppBar.setNavigationOnClickListener { finish() }

        val libraryName = intent.getStringExtra(EXTRA_LIBRARY_NAME).orEmpty()
        val memberName = intent.getStringExtra(EXTRA_MEMBER_NAME).orEmpty()
        val memberNumber = intent.getStringExtra(EXTRA_MEMBER_NUMBER).orEmpty()
        val themeColor = intent.getStringExtra(EXTRA_THEME_COLOR).orEmpty()
        val accentColor = intent.getStringExtra(EXTRA_ACCENT_COLOR).orEmpty()
        val palette = CardColorPalette.from(themeColor, accentColor)

        binding.libraryNameText.text = libraryName
        binding.memberNameText.text = memberName
        binding.memberNumberText.text = memberNumber
        val scene = pickScene(memberNumber)
        binding.barcodePanel.backgroundTintList =
            android.content.res.ColorStateList.valueOf(palette.barcodeBackgroundColor)
        binding.barcodeDecorationTopStart.setImageResource(scene.topStartRes)
        binding.barcodeDecorationTopEnd.setImageResource(scene.topEndRes)
        binding.barcodeDecorationBottomStart.setImageResource(scene.bottomStartRes)
        binding.barcodeDecorationBottomEnd.setImageResource(scene.bottomEndRes)
        binding.barcodeImage.backgroundTintList =
            android.content.res.ColorStateList.valueOf(palette.barcodeBackgroundColor)
        binding.barcodeImage.setImageBitmap(
            BarcodeBitmapFactory.createCode128(
                value = memberNumber,
                width = 1600,
                height = 480,
                barColor = Color.BLACK,
                backgroundColor = palette.barcodeBackgroundColor
            )
        )
    }

    override fun onResume() {
        super.onResume()
        val params = window.attributes
        params.screenBrightness = 1f
        window.attributes = params
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    override fun onPause() {
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        super.onPause()
    }

    companion object {
        const val EXTRA_LIBRARY_NAME = "extra_library_name"
        const val EXTRA_MEMBER_NAME = "extra_member_name"
        const val EXTRA_MEMBER_NUMBER = "extra_member_number"
        const val EXTRA_THEME_COLOR = "extra_theme_color"
        const val EXTRA_ACCENT_COLOR = "extra_accent_color"
    }

    private fun pickScene(memberNumber: String): DecorationScene {
        val options = listOf(
            DecorationScene(
                topStartRes = R.drawable.ic_scene_music_note,
                topEndRes = R.drawable.ic_scene_flower_pot,
                bottomStartRes = R.drawable.ic_scene_tulip,
                bottomEndRes = R.drawable.ic_scene_bear_doll
            ),
            DecorationScene(
                topStartRes = R.drawable.ic_scene_fish,
                topEndRes = R.drawable.ic_scene_book,
                bottomStartRes = R.drawable.ic_scene_flower_pot,
                bottomEndRes = R.drawable.ic_scene_bunny_doll
            ),
            DecorationScene(
                topStartRes = R.drawable.ic_scene_tulip,
                topEndRes = R.drawable.ic_scene_bear_doll,
                bottomStartRes = R.drawable.ic_scene_fish,
                bottomEndRes = R.drawable.ic_scene_book
            ),
            DecorationScene(
                topStartRes = R.drawable.ic_scene_bunny_doll,
                topEndRes = R.drawable.ic_scene_music_note,
                bottomStartRes = R.drawable.ic_scene_book,
                bottomEndRes = R.drawable.ic_scene_flower_pot
            )
        )
        val index = (memberNumber.hashCode() and Int.MAX_VALUE) % options.size
        return options[index]
    }

    private data class DecorationScene(
        @DrawableRes val topStartRes: Int,
        @DrawableRes val topEndRes: Int,
        @DrawableRes val bottomStartRes: Int,
        @DrawableRes val bottomEndRes: Int
    )
}
