import android.content.Context
import android.widget.EditText
import androidx.appcompat.app.AlertDialog

class TextViewEditDialog(
    private val context: Context,
    private val title: String,
    private val hint: String
) {
    fun show(onSubmit: (String) -> Unit) {
        val editText = EditText(context).apply {
            this.hint = this@TextViewEditDialog.hint
        }

        AlertDialog.Builder(context)
            .setTitle(title)
            .setView(editText)
            .setPositiveButton("Submit") { _, _ ->
                val input = editText.text.toString().trim()
                if (input.isNotEmpty()) {
                    onSubmit(input)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
