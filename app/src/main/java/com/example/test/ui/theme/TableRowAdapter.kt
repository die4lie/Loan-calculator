package com.example.test.ui.theme

import android.annotation.SuppressLint
import android.content.res.Resources
import android.graphics.Typeface
import android.os.Build
import android.util.Log
import android.util.StringBuilderPrinter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Cyan
import androidx.core.view.marginStart
import androidx.recyclerview.widget.RecyclerView
import com.example.test.R
import java.lang.Float

class TableRowAdapter(val paymentsList: ArrayList<PeriodData>,
                      private val parentView: View,
                      private var  maxWidthMonth : Int,
                      private var maxWidthInterest: Int,
                      private var maxWidthPrincipal: Int,
                      private var maxBalanceWidth: Int,
    ) :
    RecyclerView.Adapter<TableRowAdapter.ViewHolder>() {
    private val VIEW_TYPE_HEADER = 0
    private val header_text_size : kotlin.Float = 18.0F
    private val row_text_size : kotlin.Float = 15.0F

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val interest_part: TextView = view.findViewById(R.id.interest_part)
        val month_part : TextView = view.findViewById<TextView>(R.id.periodMonth)
        val principal_part: TextView = view.findViewById(R.id.principal_part)
        val balance_part: TextView = view.findViewById(R.id.balance)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.table_row_layout, parent, false)

        return ViewHolder(view)
    }

    override fun getItemCount(): Int = paymentsList.size + 1


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if(position == VIEW_TYPE_HEADER){

            //---------------------------------------------------------------------------
            // month textview setup
            //---------------------------------------------------------------------------
            holder.month_part.setTypeface(null, Typeface.BOLD)
            holder.month_part.textSize = header_text_size
            holder.month_part.text = "Month";
            holder.month_part.measure(
                View.MeasureSpec.UNSPECIFIED,
                View.MeasureSpec.UNSPECIFIED
            )
            if(holder.month_part.measuredWidth > maxWidthMonth) {
                maxWidthMonth = holder.month_part.measuredWidth
            }
            holder.month_part.width = maxWidthMonth
            //---------------------------------------------------------------------------


            //---------------------------------------------------------------------------
            // interest textview setup
            //---------------------------------------------------------------------------
            holder.interest_part.setTypeface(null, Typeface.BOLD)
            holder.interest_part.textSize = header_text_size
            holder.interest_part.text = "Interest"
            holder.interest_part.measure(
                View.MeasureSpec.UNSPECIFIED,
                View.MeasureSpec.UNSPECIFIED
            )

            if(holder.interest_part.measuredWidth > maxWidthInterest) {
                maxWidthInterest = holder.interest_part.measuredWidth
            }
            holder.interest_part.width = maxWidthInterest
            //---------------------------------------------------------------------------


            //---------------------------------------------------------------------------
            // principal textview setup
            //---------------------------------------------------------------------------
            holder.principal_part.setTypeface(null, Typeface.BOLD)
            holder.principal_part.textSize = header_text_size
            holder.principal_part.text = "Principal"
            holder.principal_part.measure(
                View.MeasureSpec.UNSPECIFIED,
                View.MeasureSpec.UNSPECIFIED
            )
            if(holder.principal_part.measuredWidth > maxWidthInterest) {
                maxWidthPrincipal = holder.principal_part.measuredWidth
            }
            holder.principal_part.width = maxWidthPrincipal
            //---------------------------------------------------------------------------


            //---------------------------------------------------------------------------
            // balance textview setup
            //---------------------------------------------------------------------------
            Log.d("---->", maxBalanceWidth.toString())
            holder.balance_part.setTypeface(null, Typeface.BOLD)
            holder.balance_part.textSize = header_text_size
            holder.balance_part.text = "Balance"
            holder.balance_part.measure(
                View.MeasureSpec.UNSPECIFIED,
                View.MeasureSpec.UNSPECIFIED
            )
            if(holder.balance_part.measuredWidth > maxBalanceWidth){
                maxBalanceWidth = holder.balance_part.measuredWidth
            }
            holder.balance_part.width = maxBalanceWidth
            Log.d("+++++>", maxBalanceWidth.toString())
            //---------------------------------------------------------------------------

        }

        if(position > VIEW_TYPE_HEADER) {
            val paymentDetails = paymentsList[position-1]

            //holder.interest_part.text = paymentDetails.monthlyInterest.toString()
            "%.2f".format(paymentDetails.monthlyInterest).also { holder.interest_part.text = it }
            holder.interest_part.setTypeface(null, Typeface.NORMAL)
            holder.interest_part.textSize = row_text_size
            holder.interest_part.width = maxWidthInterest


            //holder.principal_part.text = paymentDetails.monthlyPrincipal.toString()
            "%.2f".format(paymentDetails.monthlyPrincipal).also { holder.principal_part.text = it }
            holder.principal_part.setTypeface(null, Typeface.NORMAL)
            holder.principal_part.textSize = row_text_size
            holder.principal_part.width = maxWidthPrincipal

            //holder.balance_part.text = paymentDetails.balanceAtEndOfMonth.toString()
            "%.2f".format(paymentDetails.balanceAtEndOfMonth).also { holder.balance_part.text = it }
            holder.balance_part.setTypeface(null, Typeface.NORMAL)
            holder.balance_part.textSize = row_text_size
            holder.balance_part.width = maxBalanceWidth


            holder.month_part.text = "${position - 1}"
            "%d".format(position).also { holder.month_part.text = it }
            holder.month_part.textSize = row_text_size
            holder.month_part.setTypeface(null, Typeface.NORMAL)
            holder.month_part.width = maxWidthMonth
        }
    }

}