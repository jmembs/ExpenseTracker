package com.example.expensetracker

/**
 * Personalised lab parameters, derived from my matric number.
 *
 * Student: Damiete Membere, Matric No: U23SE1005
 * N = 1005 (last four digits of the matric number, as confirmed by the lecturer)
 */
object Personal {
    const val N = 1005

    /** Exercise 2.1: default date range covers the last K months. K = 1 + (N mod 6) = 4 */
    const val K = 1 + (N % 6)

    /** Exercise 2.2: date picker defaults to D days before today. D = 1 + (N mod 28) = 26 */
    const val D = 1 + (N % 28)

    /** Exercise 2.3: undo window in seconds. W = 3 + (N mod 6) = 6 */
    const val W = 3 + (N % 6)
}
