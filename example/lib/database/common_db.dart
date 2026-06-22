// Define async helpers for database path and initialization

import 'package:sqflite/sqflite.dart';

import '../utils/db_utils.dart';

class CommonDBManager{
  static Database? _instance;

  static Future<Database> get instance async{
    _instance ??= await _createCommonDatabase();
    return Future.value(_instance);
  }

  static Future<Database> _createCommonDatabase() async {
    // Resolve database path
    final path = await getDatabasePath('common.db');

    // Open database
    final database = openDatabase(
      path,
      version: 1,
      // Create table on first database creation
      onCreate: (db, version) {
        db.execute(TABLE_CREATE_SQL);
      },
    );
    return database;
  }

}



const String TABLE_CREATE_SQL = """
  CREATE TABLE device_log(id INTEGER PRIMARY KEY AUTOINCREMENT, time TEXT,content TEXT,type TEXT)
""";