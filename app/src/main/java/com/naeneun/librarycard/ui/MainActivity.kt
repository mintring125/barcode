package com.naeneun.librarycard.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.CompositePageTransformer
import androidx.viewpager2.widget.MarginPageTransformer
import androidx.viewpager2.widget.ViewPager2
import com.naeneun.librarycard.R
import com.naeneun.librarycard.data.LibraryCard
import com.naeneun.librarycard.databinding.ActivityMainBinding
import kotlin.math.abs

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private val adapter = CardPagerAdapter(::openDetail)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupPager()

        binding.addButton.setOnClickListener {
            startActivity(Intent(this, AddCardActivity::class.java))
        }

        viewModel.cards.observe(this) { cards ->
            adapter.submitList(cards)
            binding.emptyText.alpha = if (cards.isEmpty()) 1f else 0f
            updateIndicator(binding.cardPager.currentItem, cards.size)
        }
    }

    override fun onResume() {
        super.onResume()
        updateIndicator(binding.cardPager.currentItem, adapter.itemCount)
    }

    private fun setupPager() {
        binding.cardPager.adapter = adapter
        binding.cardPager.offscreenPageLimit = 3
        binding.cardPager.setPageTransformer(
            CompositePageTransformer().apply {
                addTransformer(MarginPageTransformer(28))
                addTransformer { page, position ->
                    page.scaleY = 0.94f + (1f - abs(position)) * 0.06f
                    page.translationY = abs(position) * 16f
                    page.alpha = 0.72f + (1f - abs(position)) * 0.28f
                }
            }
        )
        binding.cardPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateIndicator(position, adapter.itemCount)
            }
        })
    }

    private fun updateIndicator(position: Int, total: Int) {
        binding.pageIndicator.text = if (total == 0) {
            getString(R.string.no_cards)
        } else {
            getString(R.string.page_indicator, position + 1, total)
        }
    }

    private fun openDetail(card: LibraryCard) {
        startActivity(
            Intent(this, BarcodeDetailActivity::class.java).apply {
                putExtra(BarcodeDetailActivity.EXTRA_LIBRARY_NAME, card.libraryName)
                putExtra(BarcodeDetailActivity.EXTRA_MEMBER_NAME, card.memberName)
                putExtra(BarcodeDetailActivity.EXTRA_MEMBER_NUMBER, card.memberNumber)
                putExtra(BarcodeDetailActivity.EXTRA_THEME_COLOR, card.themeColorHex)
                putExtra(BarcodeDetailActivity.EXTRA_ACCENT_COLOR, card.accentColorHex)
            }
        )
    }
}
