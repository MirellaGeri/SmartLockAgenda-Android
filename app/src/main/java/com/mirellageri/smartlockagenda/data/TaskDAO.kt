package com.mirellageri.smartlockagenda.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.util.Log
import com.mirellageri.smartlockagenda.utils.DatabaseManager

class TaskDAO(val context: Context) {
    lateinit var db : SQLiteDatabase
    fun openDB(){
        db = DatabaseManager(context).writableDatabase
    }
    fun closeDB(){
        db.close()
    }
    fun save(task : Task){
        if (task.id == -1){
            insert(task)
        }else{
            update(task)
        }
    }
    private fun getContentValue(task: Task): ContentValues{
        val values = ContentValues()
        values.put(Task.COLUMN_TITLE,task.title)
        values.put(Task.COLUMN_PARENT_HOUR, task.parentHour)
        values.put(Task.COLUMN_START_TIME, task.startTime)
        values.put(Task.COLUMN_END_TIME,task.endTime)
        values.put(Task.COLUMN_IS_ACTIVE,task.isActive)
        return values
    }
    fun insert(task: Task){
        openDB()
        val values = getContentValue(task)
        try {
            val newRowId = db.insertOrThrow(Task.TABLE_NAME,null,values)
            Log.i("DATABASE", "New row inserted in table ${Task.TABLE_NAME} with id: $newRowId")
        }catch (e : Exception){
            Log.e("DATABASE",e.localizedMessage,e)
        }finally {
            closeDB()
        }
    }
    fun update(task : Task){
        openDB()
        val values = getContentValue(task)
        try {
            val updatedRows = db.update(Task.TABLE_NAME,values,"${Task.COLUMN_ID} = ${task.id}",null)
            Log.i("DATABASE", "$updatedRows rows updated in table ${Task.TABLE_NAME}")
        }catch (e : Exception){
            Log.e("DATABASE",e.localizedMessage,e)
        }finally {
            closeDB()
        }
    }
    private fun cursorToEntity(cursor : Cursor): Task{
        val id = cursor.getInt(cursor.getColumnIndexOrThrow(Task.COLUMN_ID))
        val title = cursor.getString(cursor.getColumnIndexOrThrow(Task.COLUMN_TITLE))
        val hour = cursor.getString(cursor.getColumnIndexOrThrow(Task.COLUMN_PARENT_HOUR))
        val isActive = cursor.getInt(cursor.getColumnIndexOrThrow(Task.COLUMN_IS_ACTIVE)) == 1
        val startDateIdx = cursor.getColumnIndex(Task.COLUMN_START_TIME)
        val startDate = if (startDateIdx != -1 && !cursor.isNull(startDateIdx)) {
            cursor.getString(startDateIdx)
        } else ""

        val endDateIdx = cursor.getColumnIndex(Task.COLUMN_END_TIME)
        val endDate = if (endDateIdx != -1 && !cursor.isNull(endDateIdx)) {
            cursor.getString(endDateIdx)
        } else ""

        return Task(id,hour,startDate,endDate,title,isActive)
    }
    fun findAll(): List<Task>{
        openDB()
        val projectList = mutableListOf<Task>()
        try {
            val cursor = db.query(
                Task.TABLE_NAME,   // The table to query
                null,             // The array of columns to return (pass null to get all)
                null,              // The columns for the WHERE clause
                null,          // The values for the WHERE clause
                null,                   // don't group the rows
                null,                   // don't filter by row groups
                "${Task.COLUMN_ID}"               // The sort order
            )
            while (cursor.moveToNext()){
                val project = cursorToEntity(cursor)
                projectList.add(project)
            }
        }catch (e : Exception){
            Log.e("DATABASE", e.localizedMessage,e)
        }finally {
            closeDB()
        }
        return projectList
    }
    fun findById(id :Int) : Task?{
        openDB()
        var project: Task? = null
        try {
            val cursor = db.query(
                Task.TABLE_NAME,   // The table to query
                null,             // The array of columns to return (pass null to get all)
                "${Task.COLUMN_ID} = $id",              // The columns for the WHERE clause
                null,          // The values for the WHERE clause
                null,                   // don't group the rows
                null,                   // don't filter by row groups
                null               // The sort order
            )
            if (cursor.moveToNext()) {
                project = cursorToEntity(cursor)
            }
        }catch (e: Exception){
            Log.e("DATABASE", e.localizedMessage,e)
        }finally {
            closeDB()
        }
        return project
    }
}