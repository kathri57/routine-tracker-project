package si.uni_lj.fri.pbd.routinetracker

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import si.uni_lj.fri.pbd.routinetracker.data.entity.RoutineExecution
import si.uni_lj.fri.pbd.routinetracker.databinding.ItemExecutionBinding

class RoutineExecutionAdapter :
    RecyclerView.Adapter<RoutineExecutionAdapter.ExecutionViewHolder>() {


    private val items = mutableListOf<RoutineExecution>()
    private val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

    inner class ExecutionViewHolder(val binding: ItemExecutionBinding) :
        RecyclerView.ViewHolder(binding.root)

    // creates a new ViewHolder when needed
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExecutionViewHolder {
        val binding = ItemExecutionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ExecutionViewHolder(binding)
    }

    // binds data from a RoutineExecution object to the UI elements
    override fun onBindViewHolder(holder: ExecutionViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvExecutionDate.text = dateFormat.format(Date(item.date))
        holder.binding.tvExecutionStatus.text =
            if (item.completed) "Completed" else "Missed"
    }

    // returns the total number of items in the list
    override fun getItemCount(): Int = items.size

    // updates the adapter data and refreshes the list
    fun submitList(newItems: List<RoutineExecution>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}