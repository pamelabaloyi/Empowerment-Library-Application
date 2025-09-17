// BookAdapter.kt
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.empowermentlibrary.Book
import com.example.empowermentlibrary.BookDetailsActivity
import com.example.empowermentlibrary.R

class BookAdapter(private val books: List<Book>) : RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    class BookViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.bookTitle)
        val author: TextView = itemView.findViewById(R.id.bookAuthor)
        val year: TextView = itemView.findViewById(R.id.bookYear)
        val image: ImageView = itemView.findViewById(R.id.bookImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_book_card, parent, false)
        return BookViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        val book = books[position]
        holder.title.text = book.title
        holder.author.text = "by ${book.author}"
        holder.year.text = "Published: ${book.year}"
        holder.image.setImageResource(book.imageResId)

        // Optional: Click to open PDF
        holder.itemView.setOnClickListener {
//            val context = it.context
//            val intent = Intent(Intent.ACTION_VIEW)
//            intent.setDataAndType(Uri.parse(book.pdfUrl), "application/pdf")
//            intent.flags = Intent.FLAG_ACTIVITY_NO_HISTORY
//            context.startActivity(intent)

            val context = it.context
            val intent = Intent(context, BookDetailsActivity::class.java).apply {
                putExtra("title", book.title)
                putExtra("author", book.author)
                putExtra("year", book.year)
                putExtra("cover", book.imageResId)
                putExtra("pdf", book.pdfUrl)
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = books.size
}
