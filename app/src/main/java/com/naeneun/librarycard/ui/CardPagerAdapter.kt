package com.naeneun.librarycard.ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.naeneun.librarycard.data.LibraryCard
import com.naeneun.librarycard.databinding.ItemCardPageBinding
import com.naeneun.librarycard.util.BarcodeBitmapFactory
import com.naeneun.librarycard.util.CardColorPalette

class CardPagerAdapter(
    private val onClick: (LibraryCard) -> Unit
) : RecyclerView.Adapter<CardPagerAdapter.CardViewHolder>() {

    private var items: List<LibraryCard> = emptyList()

    fun submitList(cards: List<LibraryCard>) {
        items = cards
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val binding = ItemCardPageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CardViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        holder.bind(items[position], onClick)
    }

    override fun getItemCount(): Int = items.size

    class CardViewHolder(
        private val binding: ItemCardPageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(card: LibraryCard, onClick: (LibraryCard) -> Unit) {
            val palette = CardColorPalette.from(card.themeColorHex, card.accentColorHex)
            binding.passCard.setCardBackgroundColor(palette.cardColor)
            binding.libraryNameText.text = card.libraryName
            binding.memberNameText.text = card.memberName
            binding.memberNumberText.text = card.memberNumber
            binding.barcodePreview.setImageBitmap(
                BarcodeBitmapFactory.createCode128(
                    value = card.memberNumber,
                    width = 1200,
                    height = 260,
                    barColor = Color.BLACK,
                    backgroundColor = palette.barcodeBackgroundColor
                )
            )
            binding.root.setOnClickListener { onClick(card) }
        }
    }
}
