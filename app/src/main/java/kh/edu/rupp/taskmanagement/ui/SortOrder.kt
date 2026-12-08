package kh.edu.rupp.taskmanagement.ui

import kh.edu.rupp.taskmanagement.R

enum class SortOrder(val label: Int) {
    DUE_DATE(R.string.sort_due_date),
    PRIORITY(R.string.sort_priority),
    TITLE(R.string.sort_title)
}
