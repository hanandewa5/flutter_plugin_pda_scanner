import 'package:path/path.dart';
import 'package:path_provider/path_provider.dart';

Future<String> getDatabasePath(String dbName) async {
  // Get app document directory
  final directory = await getApplicationDocumentsDirectory();
  // Join full database path
  final path = join(directory.path, dbName);
  return path;
}

