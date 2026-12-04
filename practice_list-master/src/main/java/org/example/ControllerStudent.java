

package org.example;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.sql.*;
import java.util.*;

@RestController
public class ControllerStudent {
    private final DataSource dataSource;

    public ControllerStudent(DataSource dataSource) {
        this.dataSource = dataSource;
    }
    @Operation(summary = "Запрос на студентов по подстроке",description = """
            Запрос принимает произвольную строку и возвращает json со списком людей\n
            {\n
              "status": "success",\n
              "error": "none",\n
              "count_rows": 2,\n
              "rows": [\n
                {\n
                  "id": 231,\n
                  "name": "Алексей Иванов"\n
                },\n
                {\n
                  "id": 43334,\n
                  "name": "Елена Кузнецова"\n
                }\n
              ]\n
            }\n
            """)
    @ApiResponse(responseCode = "200", description = "Приветствие успешно возвращено")
    @GetMapping("/GetNameStudent")
    public ResponseEntity GetNameStudent(@RequestParam(required = false, defaultValue = "")  String ContextName) {

        List<Map<String, Object>> rows = new ArrayList<>();
        int countRows = 0;
        try (Connection conn = dataSource.getConnection()) {
            // Подключение к бд
            System.out.println("Подключено к PostgreSQL!");
            conn.setSchema("uni");
            try (Statement stmt = conn.createStatement();
                 ResultSet result = stmt.executeQuery("select s.id, \n" +
                         "    s.name \n" +
                         "from  uni.student as s \n" +
                         "where LOWER(s.name) like('%" + ContextName.toLowerCase() + "%')")) {
                //SQL запрос в бд
                ResultSetMetaData metaData = result.getMetaData();
                int columnCount = metaData.getColumnCount();
                while (result.next()) {
                    // Собираем каждую строку из ответа запроса
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        String columnName = metaData.getColumnName(i);
                        Object value = result.getObject(i);
                        row.put(columnName, value);
                    }
                    rows.add(row);
                }
                countRows = rows.size();
                Map<String, Object> successResponse = new LinkedHashMap<>();
                successResponse.put("status", "success");
                successResponse.put("error", "none");
                successResponse.put("count_rows", countRows);
                successResponse.put("rows", rows);
                return ResponseEntity.status(200).body(successResponse);
            } catch (SQLException e) {
                //Ошибка запроса в бд
                System.err.println("Ошибка выполнения запроса: " + e.getMessage());
                Map<String, Object> queryErrorResponse = new LinkedHashMap<>();
                queryErrorResponse.put("status", "error");
                queryErrorResponse.put("error", "Ошибка выполнения SQL-запроса");
                return ResponseEntity.status(500).body(queryErrorResponse);
            }
        } catch (SQLException e) {
            //Ошибка подключения
            System.err.println("Ошибка подключения: " + e.getMessage());

            Map<String, Object> errorResponse = new LinkedHashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("error", e.getMessage());
            return  ResponseEntity.status(500).body(errorResponse);
        }
    }
    @Operation(summary = "Запрос на название университетов по подстроке", description = """
            Запрос принимает произвольную строку и возвращает json со списком названий университетов \n
            {\n
                 "status": "success",\n
                 "error": "none",\n
                 "count_rows": 2,\n
                 "rows": [\n
                   {\n
                     "univercity": "Казанский Федеральный Университет"\n
                   },\n
                   {\n
                     "univercity": "Сибирский Федеральный Университет"\n
                   }\n
                 ]\n
            }
            """)
    @ApiResponse(responseCode = "200", description = "Приветствие успешно возвращено")
    @GetMapping("/GetNameUni")
    public ResponseEntity GetNameUni(@RequestParam(required = false, defaultValue = "")  String ContextUni) {
        List<Map<String, Object>> rows = new ArrayList<>();
        int countRows = 0;
        try (Connection conn = dataSource.getConnection()){
            //Подключение к бд
            System.out.println("Подключено к PostgreSQL!");
            conn.setSchema("uni");
            try (Statement stmt = conn.createStatement();
                 ResultSet result = stmt.executeQuery("select distinct s.univercity \n" +
                         "from  uni.student as s \n" +
                         "where LOWER(s.univercity) like('%" + ContextUni.toLowerCase() + "%')")) {
                //Запрос в БД
                ResultSetMetaData metaData = result.getMetaData();
                int columnCount = metaData.getColumnCount();
                while (result.next()) {
                    // Собираем каждую строку из ответа запроса
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        String columnName = metaData.getColumnName(i);
                        Object value = result.getObject(i);
                        row.put(columnName, value);
                    }
                    rows.add(row);
                }
                countRows = rows.size();
                Map<String, Object> successResponse = new LinkedHashMap<>();
                successResponse.put("status", "success");
                successResponse.put("error", "none");
                successResponse.put("count_rows", countRows);
                successResponse.put("rows", rows);
                return ResponseEntity.status(200).body(successResponse);
            } catch (SQLException e) {
                //Ошибка выполнения запроса
                System.err.println("Ошибка выполнения запроса: " + e.getMessage());
                Map<String, Object> queryErrorResponse = new LinkedHashMap<>();
                queryErrorResponse.put("status", "error");
                queryErrorResponse.put("rows", new ArrayList<>());
                return ResponseEntity.status(500).body(queryErrorResponse);
            }
        } catch (SQLException e) {
            // Ошибка подключения
            System.err.println("Ошибка подключения: " + e.getMessage());

            Map<String, Object> errorResponse = new LinkedHashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
    @Operation(summary = "Запрос на название факультетов по подстроке", description =  """
            Запрос принимает произвольную строку и возвращает json со списком названий факультетов\n 
            {\n
            "status": "success",\n
            "error": "none",\n
            "count_rows": 3,\n
            "rows": [\n
              {\n
                "department": "Факультет Автоматизации и Информатики"\n
              },\n
              {\n
                "department": "Институт Информационных Технологий"\n
              },\n
              {\n
                "department": "Факультет Телекоммуникаций"\n
              }\n
            ]\n
          }
            """)
    @ApiResponse(responseCode = "200", description = "Приветствие успешно возвращено")
    @GetMapping("/GetNameDep")
    public ResponseEntity GetNameDep(@RequestParam(required = false, defaultValue = "")  String ContextDep) {
        List<Map<String, Object>> rows = new ArrayList<>();
        int countRows = 0;
        try (Connection conn = dataSource.getConnection()) {
            // Подключение к бд
            System.out.println("Подключено к PostgreSQL!");
            conn.setSchema("uni");
            try (Statement stmt = conn.createStatement();
                 ResultSet result = stmt.executeQuery("select distinct s.department \n" +
                         "from  uni.student as s \n" +
                         "where LOWER(s.department) like('%" + ContextDep.toLowerCase() + "%')")) {
                //Запрос в БД
                ResultSetMetaData metaData = result.getMetaData();
                int columnCount = metaData.getColumnCount();
                while (result.next()) {
                    // Собираем каждую строку из ответа запроса
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        String columnName = metaData.getColumnName(i);
                        Object value = result.getObject(i);
                        row.put(columnName, value);
                    }
                    rows.add(row);
                }
                countRows = rows.size();
                Map<String, Object> successResponse = new LinkedHashMap<>();
                successResponse.put("status", "success");
                successResponse.put("error", "none");
                successResponse.put("count_rows", countRows);
                successResponse.put("rows", rows);
                return ResponseEntity.status(200).body(successResponse);
            } catch (SQLException e) {
                //Ошибка выполнения запроса
                System.err.println("Ошибка выполнения запроса: " + e.getMessage());
                Map<String, Object> queryErrorResponse = new LinkedHashMap<>();
                queryErrorResponse.put("status", "error");
                queryErrorResponse.put("error", "Ошибка выполнения SQL-запроса");
                return ResponseEntity.status(500).body(queryErrorResponse);
            }
        } catch (SQLException e) {
            // Ошибка подключения
            System.err.println("Ошибка подключения: " + e.getMessage());

            Map<String, Object> errorResponse = new LinkedHashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
}
