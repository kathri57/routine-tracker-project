package si.uni_lj.fri.pbd.routinetracker

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import si.uni_lj.fri.pbd.routinetracker.databinding.ItemRoutineBinding
import si.uni_lj.fri.pbd.routinetracker.ui.RoutineListItem

class RoutineAdapter(
    private var routines: MutableList<RoutineListItem>,
    private val onClick: (RoutineListItem) -> Unit,
    private val onLongClick: (RoutineListItem) -> Unit
) : RecyclerView.Adapter<RoutineAdapter.RoutineViewHolder>() {

    inner class RoutineViewHolder(val binding: ItemRoutineBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoutineViewHolder {
        val binding = ItemRoutineBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return RoutineViewHolder(binding)
    }

    // binds routine data to UI elements for each item
    override fun onBindViewHolder(holder: RoutineViewHolder, position: Int) {
        val item = routines[position]
        val routine = item.toRoutine()

        holder.binding.tvItemName.text = routine.name
        holder.binding.tvItemType.text = routine.type

        val startH = (routine.startTime / 60).toInt()
        val startM = (routine.startTime % 60).toInt()
        val endH = (routine.endTime / 60).toInt()
        val endM = (routine.endTime % 60).toInt()

        holder.binding.tvItemTime.text =
            "%02d:%02d - %02d:%02d".format(startH, startM, endH, endM)

        // display last execution status
        holder.binding.tvItemStatus.text = when (item.lastCompleted) {
            true -> "Last: Completed"
            false -> "Last: Missed"
            null -> "Last: No history"
            else -> "Last: No history"
        }

        holder.binding.root.setOnClickListener { onClick(item) }

        holder.binding.root.setOnLongClickListener {
            onLongClick(item)
            true
        }
    }

    override fun getItemCount() = routines.size

    fun updateList(newRoutines: List<RoutineListItem>) {
        routines.clear()
        routines.addAll(newRoutines)
        notifyDataSetChanged()
    }
}