package com.mehmetalioyur.recipeapp.ui.details.ingredients

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.RequestManager
import com.mehmetalioyur.recipeapp.databinding.RowIngredientBinding
import javax.inject.Inject

data class IngredientListItem(
    val ingredient: String,
    val measure: String
)

class IngredientsRecyclerAdapter @Inject constructor(
    private val glide: RequestManager
) : RecyclerView.Adapter<IngredientsRecyclerAdapter.IngredientsViewHolder>() {

    inner class IngredientsViewHolder(
        private val itemBinding: RowIngredientBinding
    ) : RecyclerView.ViewHolder(itemBinding.root) {
        fun bind(item: IngredientListItem) {
            itemBinding.ingredientName.text = item.ingredient
            itemBinding.measureName.text = item.measure
            glide.load("https://www.themealdb.com/images/ingredients/${item.ingredient}-Small.png")
                .into(itemBinding.ingredientImage)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IngredientsViewHolder {
        val view = RowIngredientBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return IngredientsViewHolder(view)
    }

    override fun onBindViewHolder(holder: IngredientsViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int {
        return items.size
    }

    private val diffUtil = object : DiffUtil.ItemCallback<IngredientListItem>() {
        override fun areItemsTheSame(oldItem: IngredientListItem, newItem: IngredientListItem): Boolean {
            return oldItem == newItem
        }

        override fun areContentsTheSame(oldItem: IngredientListItem, newItem: IngredientListItem): Boolean {
            return oldItem == newItem
        }
    }

    private val recyclerListDiffer = AsyncListDiffer(this, diffUtil)

    var items: List<IngredientListItem>
        get() = recyclerListDiffer.currentList
        set(value) {
            recyclerListDiffer.submitList(value)
        }
}
