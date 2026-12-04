package org.example;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.converters.models.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import javax.sql.DataSource;
import java.sql.*;
import java.util.*;

@RestController
public class ControllerPractice {

    private final DataSource dataSource;

    public ControllerPractice(DataSource dataSource) {
        this.dataSource = dataSource;
    }
    @Operation(summary = "Запрос на топ 3 практики", description  = """
            Запрос  возвращает json со списком практик\n
            {\n
               "status": "success",\n
               "error": "none",\n
               "count_rows": 3,\n
               "rows": [\n
                 {\n
                   "id": 78623415,\n
                   "name": "Мария Петрова",\n
                   "org": "123",\n
                   "res": "prepare"\n
                 },\n
                 {\n
                   "id": 78623412,\n
                   "name": "Мария Петрова",\n
                   "org": "456",\n
                   "res": "in_progress"\n
                 },\n
                 {\n
                   "id": 30,\n
                   "name": "Артем Григорьев",\n
                   "org": "789",\n
                   "res": "done"\n
                 }\n
               ]\n
             }\n
            """)
    @ApiResponse(responseCode = "200", description = "Приветствие успешно возвращено")
    @GetMapping("/GetTop3")
    public ResponseEntity GetTop3Practice() {
        List<Map<String, Object>> rows = new ArrayList<>();
        int countRows = 0;
        try (Connection conn = dataSource.getConnection()) {
            // Подключение к бд
            System.out.println("Подключено к PostgreSQL!");
            conn.setSchema("uni");
            try (Statement stmt = conn.createStatement();
                 ResultSet result = stmt.executeQuery("select p.id, \n" +
                         "    s.name, \n" +
                         "case\n" +
                         "when p.organization_id is null then s.univercity\n" +
                         "else o.name\n" +
                         "end as org,\n" +
                         "case " +
                         "when p.is_completed = False then 'Планируется'" +
                         "else 'Выполнена' " +
                         "end as res " +
                         "from uni.practice as p join uni.student as s \n" +
                         "on p.student_id = s.id\n" +
                         "join uni.organization  as o\n" +
                         "on p.organization_id = o.id\n" +
                         "order by p.id desc\n" +
                         "limit 3;")) {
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

    @Operation(summary = "Запрос на сбор практик", description = """
            Запрос принимает произвольную строки\n
            ContextYear - год 2025,2025,...\n
            ContextStatus - статус формата true, false\n
            ContextType - тип практики  postgraduate,educational,industrial\n
            ContextUni - название университета. Полная строка\n
            ContextDepart - название факультета. Полная строка\n
            ContextStudentId - id студента\n
            SortOrder - тип сортировки (2 слова через запятую. 1ое слово одно из : name, grade, uni, dep, date, type. Второе слово  DESC или ASC )\n
            \n 
            Запрос возвращает json со списком людей\n  
            {\n
               "status": "success",\n
               "error": "none",\n
               "count_rows": 2,\n
               "rows": [\n
                 {\n
                   "id": 78623414,\n
                   "student_id": 256,\n
                   "student_name": "Мария Петрова",\n
                   "university": "Санкт-Петербургский Политехнический Университет",\n
                   "department": "Отделение Программной Инженерии",\n
                   "type": "postgraduate",\n
                   "is_completed": true,\n
                   "grade": 8,\n
                   "start_date": "2025-01-07",\n
                   "end_date": "2025-05-24"\n
                 },\n
                 {\n
                   "id": 78623413,\n
                   "student_id": 256,\n
                   "student_name": "Мария Петрова",\n
                   "university": "Санкт-Петербургский Политехнический Университет",\n
                   "department": "Отделение Программной Инженерии",\n
                   "type": "postgraduate",\n
                   "is_completed": true,\n
                   "grade": 8,\n
                   "start_date": "2025-01-07",\n
                   "end_date": "2025-05-23"\n
                 }\n
               ]\n
             }\n
            """)
    @ApiResponse(responseCode = "200", description = "Приветствие успешно возвращено")
    @GetMapping("/GetPractice")
    public ResponseEntity GetAllPractice(@RequestParam(required = false, defaultValue = " 1=1 ") String ContextYear,
                                              @RequestParam(required = false, defaultValue = " 1=1 ") String ContextStatus,
                                              @RequestParam(required = false, defaultValue = " 1=1 ") String ContextType,
                                              @RequestParam(required = false, defaultValue = " 1=1 ") String ContextUni,
                                              @RequestParam(required = false, defaultValue = " 1=1 ") String ContextDepart,
                                              @RequestParam(required = false, defaultValue = " 1=1 ") String ContextStudentName,
                                              @RequestParam(required = false, defaultValue = " 1=1 ") String ContextOrg,
                                              @RequestParam(required = false) String SortOrder) {
        // Год, статус, тип, университет, факультет, id студента практики все из этого String
        // А так же порядок сортировки
        List<Map<String, Object>> rows = new ArrayList<>();
        int countRows = 0;
        try (Connection conn = dataSource.getConnection()) {
            // Подключение к бд
            // Замена условий в WHERE для SQL запроса
            if (!Objects.equals(ContextYear, " 1=1 "))
                ContextYear = " EXTRACT(YEAR FROM start_date) = " + ContextYear + " ";
            if (!Objects.equals( ContextStatus, " 1=1 "))
                ContextStatus = " p.is_completed = '" + ContextStatus + "' ";
            if (!Objects.equals( ContextType, " 1=1 ") )
                ContextType = " p.practice_type = '" + ContextType + "' ";
            if (!Objects.equals( ContextUni , " 1=1 "))
                ContextUni = " s.univercity = '" + ContextUni + "' ";
            if (!Objects.equals( ContextDepart , " 1=1 ") )
                ContextDepart = " s.department = '" + ContextDepart + "' ";
            if (!Objects.equals( ContextStudentName , " 1=1 "))
                ContextStudentName = " LOWER(s.name) like('%" + ContextStudentName.toLowerCase() + "%') ";
            if (!Objects.equals( ContextOrg , " 1=1 "))
                ContextOrg = " LOWER(o.name) like('%" + ContextOrg.toLowerCase() + "%') ";

            if (SortOrder == null)
                SortOrder = "";
            else
                switch (SortOrder.split(",")[0]) {
                    case "name":
                        SortOrder = " order by s.name " + SortOrder.split(",")[1];
                        break;
                    case "grade":
                        SortOrder = " order by p.grade " + SortOrder.split(",")[1];
                        break;
                    case "uni":
                        SortOrder = " order by s.univercity " + SortOrder.split(",")[1];
                        break;
                    case "dep":
                        SortOrder = " order by s.department " + SortOrder.split(",")[1];
                        break;
                    case "date":
                        SortOrder = " order by p.start_date " + SortOrder.split(",")[1];
                        break;
                    case "type":
                        SortOrder = " order by p.practice_type " + SortOrder.split(",")[1];
                        break;
                    default:
                        SortOrder = "";
                        break;
                }

            System.out.println("Подключено к PostgreSQL!");
            conn.setSchema("uni");
            try (Statement stmt = conn.createStatement();
                 ResultSet result = stmt.executeQuery("select  " +
                         "p.id as id, "+
                         "s.id as student_id, " +
                         "s.name as student_name, " +
                         "s.univercity as university, " +
                         "s.department as department, " +
                         " p.practice_type as type, " +
                         " o.name as org,\n" +
                         " p.is_completed as is_completed, " +
                         " p.grade as grade," +
                         "p.start_date, " +
                         "p.end_date, " +
                         "sup_uni.name as uni_sup_name, " +
                         "sup_org.name as company_sup_name, " +
                         "sup_uni.id as uni_sup_id, " +
                         "sup_org.id as company_sup_id " +
                         "from uni.practice as p join uni.student as s \n" +
                         "on p.student_id = s.id\n" +
                         "left join uni.organization  as o\n" +
                         "on p.organization_id = o.id\n" +
                         "left join uni.supervisor as sup_uni on p.uni_sup_id = sup_uni.id " +
                         "left join uni.supervisor as sup_org on p.company_sup_id = sup_org.id " +
                         "WHERE" + ContextYear +
                         "AND" + ContextStatus +
                         "AND" + ContextType +
                         "AND" + ContextUni +
                         "AND" + ContextDepart +
                         "AND" + ContextStudentName +
                         "AND" + ContextOrg +  SortOrder
                 )) {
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

    @Operation(summary = "Запрос на добавление практики", description = """
            Запрос принимает произвольный json\n
            {\n
            "student_id": "123",\n
            "organization_id": "123",\n
            "uni_sup_id": "123",\n
            "company_sup_id": "123",\n
            "practice_type": "postgraduate",\n
            "start_date": "2025-12-12",\n
            "end_date": "2025-12-15",\n
            "grade": "6",\n
            "is_completed": "true"\n
            }\n
            Запрос возвращает json со списком людей\n
            {"status" : "success"}\n
            или\n
            {\n
              "status": "error",\n
              "error": "Не верные ключи в json",\n
              "count_rows": 0,\n
              "rows": []\n
            }\n
           
            """)
    @ApiResponse(responseCode = "200", description = "Приветствие успешно возвращено")
    @PostMapping("/PostPractice")
    public ResponseEntity PostPract(@RequestBody Map<String, Object> practice) {
        String keyToCheck = "key1";
        //Проверка на наличие всех компонент в json
        if (!practice.containsKey("student_id")
                || !practice.containsKey("organization_id")
                || !practice.containsKey("uni_sup_id")
                || !practice.containsKey("company_sup_id")
                || !practice.containsKey("practice_type")
                || !practice.containsKey("start_date")
                || !practice.containsKey("end_date")
                || !practice.containsKey("grade")
                || !practice.containsKey("is_completed")) {
            System.err.println("Ошибка выполнения запроса: не верные ключи в json" );
            Map<String, Object> queryErrorResponse = new LinkedHashMap<>();
            queryErrorResponse.put("status", "error");
            queryErrorResponse.put("error", "Не верные ключи в json");
            return ResponseEntity.badRequest().body( queryErrorResponse);
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        int countRows = 0;
        //Проверка на подключение
        try (Connection conn = dataSource.getConnection())  {
            // Подключение к бд
            System.out.println("Подключено к PostgreSQL!");
            conn.setSchema("uni");
            //Собираем SQL запрос с дополнений в WHERE условий
            String queary= "select count(*) " +
                    "from uni.practice as p \n" +
                    "WHERE" + " p.student_id = " + practice.get("student_id") +" " +


                    "AND" +  " p.uni_sup_id = " + practice.get("uni_sup_id")+" " +
                    "AND" + " p.company_sup_id = " + practice.get("company_sup_id")+" "+
                    "AND" + " p.practice_type = '" +  practice.get("practice_type")+"' " ;

            if(Objects.equals(practice.get("organization_id"),"null")){
                queary += "AND" + " p.organization_id is " +  practice.get("organization_id")+" ";
            }else{
                queary += "AND" + " p.organization_id = " + practice.get("organization_id")+" " ;
            }
            if(Objects.equals(practice.get("grade"),"null")){
                queary += "AND" + " p.grade is " +  practice.get("grade")+" ";
            }else{
                queary += "AND" + " p.grade = " +  practice.get("grade") + " ";
            }

            queary+="AND" + " p.start_date = '" + practice.get("start_date")+"' " +
                    "AND" + " p.end_date = '" + practice.get("end_date")+"' " +
                    "AND" + " p.is_completed = " + practice.get("is_completed");
            //Проверка на дубль

            try (Statement stmt = conn.createStatement();
                 ResultSet result = stmt.executeQuery(queary
                 )) {
                //Запрос в БД

                //Проверка на наличие дубликата в бд
                result.next();
                if(0 < result.getInt(1)){
                    //Возврат ошибки. Есть дубль
                    System.err.println("Ошибка выполнения запроса" );
                    Map<String, Object> queryErrorResponse = new LinkedHashMap<>();
                    queryErrorResponse.put("status", "error");
                    queryErrorResponse.put("error", "Есть дубль");
                    return ResponseEntity.status(409).body( queryErrorResponse);
                }

                Statement stmt1 = conn.createStatement();
                ResultSet result1 = stmt1.executeQuery("select max(id)\n" +
                         "from uni.practice");
                result1.next();
                String new_id = String.valueOf(result1.getInt(1) + 1);

                try(Statement stmt2 = conn.createStatement();
                    ){
                    //Пытаемся сделать insert с учетом того, что на Posgre есть тоже условие
                    int rowsAffected = stmt2.executeUpdate(
                            "INSERT INTO uni.practice (id, student_id, organization_id, uni_sup_id, company_sup_id,practice_type, start_date, end_date, grade, is_completed) \n" +
                                    "VALUES (" +
                                    " " + new_id + ", " +
                                    " " + practice.get("student_id") + ", " +
                                    " " + practice.get("organization_id") + ", " +
                                    " " + practice.get("uni_sup_id") + ", " +
                                    " " + practice.get("company_sup_id") + ", " +
                                    " '" + practice.get("practice_type") + "' , " +
                                    " '" + practice.get("start_date") + "' , " +
                                    " '" + practice.get("end_date") + "', " +
                                    " " + practice.get("grade") + ", " +
                                    practice.get("is_completed")+
                                    ")\n"
                    );
                    System.err.println("Успешный успех");

                    Map<String, Object> errorResponse = new LinkedHashMap<>();
                    errorResponse.put("status", "success");
                    return ResponseEntity.status(200).body(errorResponse);
                }catch (SQLException e){
                    //Ошибка выполнения запроса
                    System.err.println("Ошибка подключения: " + e.getMessage());

                    Map<String, Object> errorResponse = new LinkedHashMap<>();
                    errorResponse.put("status", "error");
                    errorResponse.put("error", "Ошибка выполнения SQL-запроса");
                    return ResponseEntity.status(500).body(errorResponse);
                }
            } catch (SQLException e) {
                //Ошибка принятый json имел непредпологаемую форму
                System.err.println("Ошибка выполнения запроса: " + e.getMessage());
                Map<String, Object> queryErrorResponse = new LinkedHashMap<>();
                queryErrorResponse.put("status", "error");
                queryErrorResponse.put("error", "Не правильно построен json");
                queryErrorResponse.put("count_rows", 0);

                queryErrorResponse.put("rows", new ArrayList<>());
                return ResponseEntity.status(500).body(queryErrorResponse);
            }


        } catch (SQLException e) {
            // Ошибка подключения
            System.err.println("Ошибка подключения: " + e.getMessage());

            Map<String, Object> errorResponse = new LinkedHashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("error", e.getMessage());
            errorResponse.put("count_rows", 0);
            errorResponse.put("rows", new ArrayList<>());
            return ResponseEntity.status(500).body(errorResponse);
        }
//        Пример json
//        {
//            "student_id": "256",
//                "organization_id": "null",
//                "uni_sup_id":"31245",
//                "company_sup_id":"87956",
//                "practice_type": "postgraduate",
//                "start_date": "2026-01-07",
//                "end_date": "2027-05-24",
//                "grade": "8",
//                "is_completed":"true"
//        }
    }

    @Operation(summary = "Запрос на изменение оценки", description = """
            Запрос принимает произвольный json\n
            {\n
            "id": "123",\n
            "grade": "6"\n
            }\n
            Запрос возвращает json со списком людей  \n
            {"status" : "success"}\n
            или\n
            {\n
              "status": "error",\n
              "error": "Не верные ключи в json",\n
              "count_rows": 0,\n
              "rows": []\n
            }\n
            """)
    @ApiResponse(responseCode = "200", description = "Приветствие успешно возвращено")
    @PatchMapping ("/PatchGrade")
    public ResponseEntity PatchGrade(@RequestBody Map<String, Object> practice){
        // Проверка на наличие нужных ключей
        if (!practice.containsKey("id")
                || !practice.containsKey("grade")) {
            System.err.println("Ошибка выполнения запроса: не верные ключи в json" );
            Map<String, Object> queryErrorResponse = new LinkedHashMap<>();
            queryErrorResponse.put("status", "error");
            queryErrorResponse.put("error", "Не верные ключи в json");
            return ResponseEntity.badRequest().body(queryErrorResponse);
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        int countRows = 0;
        //Проверка на подключение
        try (Connection conn = dataSource.getConnection())  {
            // Подключение к бд
            System.out.println("Подключено к PostgreSQL!");
            conn.setSchema("uni");
            String queary= "select count(*) " +
                    "from uni.practice as p \n" +
                    "WHERE" + " p.id = " + practice.get("id") +" " ;
            try (Statement stmt = conn.createStatement();
                 ResultSet result = stmt.executeQuery(queary)) {
                //Запрос в БД

                //Проверка на наличие такого id
                result.next();
                if(0 == result.getInt(1)){
                    System.err.println("Ошибка выполнения запроса" );
                    Map<String, Object> queryErrorResponse = new LinkedHashMap<>();
                    queryErrorResponse.put("status", "error");
                    queryErrorResponse.put("error", "Нет такого id");
                    return ResponseEntity.status(404).body(queryErrorResponse);
                }
                ResultSet res_is_compl = stmt.executeQuery( "select is_completed " +
                        "from uni.practice as p \n" +
                        "WHERE" + " p.id = " + practice.get("id") +" ");
                res_is_compl.next();
                if( res_is_compl.getBoolean(1)){
                    System.err.println("Ошибка выполнения запроса" );
                    Map<String, Object> queryErrorResponse = new LinkedHashMap<>();
                    queryErrorResponse.put("status", "error");
                    queryErrorResponse.put("error", "Практика завершена");
                    return ResponseEntity.status(409).body(queryErrorResponse);
                }
                try(Statement stmt2 = conn.createStatement();
                ){
                    //Запрос UPDATE
                    int rowsAffected = stmt2.executeUpdate(
                            "UPDATE uni.practice\n" +
                                    "SET grade = "+ practice.get("grade") + "\n"+
                                    "WHERE " +
                                    "uni.practice.is_completed = False " +
                                    "and" +  " uni.practice.id = " + practice.get("id")
                    );
                    System.err.println("Успешный успех");

                    Map<String, Object> errorResponse = new LinkedHashMap<>();
                    errorResponse.put("status", "success");
                    return ResponseEntity.status(200).body(errorResponse);
                }catch (SQLException e){
                    //Ошибка выполнения запроса
                    System.err.println("Ошибка подключения: " + e.getMessage());

                    Map<String, Object> errorResponse = new LinkedHashMap<>();
                    errorResponse.put("status", "error");
                    errorResponse.put("error", "Ошибка выполнения SQL-запроса");
                    return  ResponseEntity.status(500).body(errorResponse);
                }
            }catch (SQLException e) {

                System.err.println("Ошибка выполнения запроса: " + e.getMessage());
                Map<String, Object> queryErrorResponse = new LinkedHashMap<>();
                queryErrorResponse.put("status", "error");
                queryErrorResponse.put("error", "Не правильно устроен json");
                return ResponseEntity.status(500).body(queryErrorResponse);
            }

            }
        catch (SQLException e) {
            // Ошибка подключения
            System.err.println("Ошибка подключения: " + e.getMessage());

            Map<String, Object> errorResponse = new LinkedHashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);

        }
    }

    @Operation(summary = "Запрос на закрытие практики(после нельзя будет ее изменять)", description = """
            Запрос принимает произвольный json\n
            {\n
            "id": "123"\n
            }\n
            Запрос возвращает json со списком людей\n
            {"status" : "success"}\n
            или\n
            {\n
              "status": "error",\n
              "error": "Не верные ключи в json",\n
              "count_rows": 0,\n
              "rows": []\n
            }\n
            """)
    @ApiResponse(responseCode = "200", description = "Приветствие успешно возвращено")
    @PatchMapping ("/PatchComplete")
    public ResponseEntity PatchComplete(@RequestBody Map<String, Object> practice){
        if (!practice.containsKey("id")) {
            System.err.println("Ошибка выполнения запроса: не верные ключи в json" );
            Map<String, Object> queryErrorResponse = new LinkedHashMap<>();
            queryErrorResponse.put("status", "error");
            queryErrorResponse.put("error", "Не верные ключи в json");
            return ResponseEntity.badRequest().body(queryErrorResponse);
        }
        List<Map<String, Object>> rows = new ArrayList<>();
        int countRows = 0;
        //Проверка на подключение
        try (Connection conn = dataSource.getConnection())  {
            System.out.println("Подключено к PostgreSQL!");
            conn.setSchema("uni");
            String queary= "select count(*) " +
                    "from uni.practice as p \n" +
                    "WHERE" + " p.id = " + practice.get("id") +" " ;
            try (Statement stmt = conn.createStatement();
                ResultSet result = stmt.executeQuery(queary)) {
                //Запрос в бд

                //Проверка на наличие такого id
                result.next();
                if(0 == result.getInt(1)){
                    System.err.println("Ошибка выполнения запроса" );
                    Map<String, Object> queryErrorResponse = new LinkedHashMap<>();
                    queryErrorResponse.put("status", "error");
                    queryErrorResponse.put("error", "Нет такого id");
                    return ResponseEntity.status(404).body(queryErrorResponse);
                }
                ResultSet res_is_compl = stmt.executeQuery( "select is_completed " +
                        "from uni.practice as p \n" +
                        "WHERE" + " p.id = " + practice.get("id") +" ");
                res_is_compl.next();
                //Проверка на значение флага
                if( res_is_compl.getBoolean(1)){
                    System.err.println("Ошибка выполнения запроса" );
                    Map<String, Object> queryErrorResponse = new LinkedHashMap<>();
                    queryErrorResponse.put("status", "error");
                    queryErrorResponse.put("error", "Практика завершена");
                    return  ResponseEntity.status(409).body(queryErrorResponse);
                }
                try(Statement stmt2 = conn.createStatement();
                ){
                    //Делаем UPDATE в бд
                    int rowsAffected = stmt2.executeUpdate(
                            "UPDATE uni.practice\n" +
                                    "SET is_completed =  True \n"+
                                    "WHERE " +
                                    "uni.practice.is_completed = False " +
                                    "and" +  " uni.practice.id = " + practice.get("id")
                    );
                    System.err.println("Успешный успех");

                    Map<String, Object> errorResponse = new LinkedHashMap<>();
                    errorResponse.put("status", "success");
                    return ResponseEntity.status(200).body(errorResponse);
                }catch (SQLException e){
                    //Ошибка выполнения запроса
                    System.err.println("Ошибка подключения: " + e.getMessage());

                    Map<String, Object> errorResponse = new LinkedHashMap<>();
                    errorResponse.put("status", "error");
                    errorResponse.put("error", "Ошибка выполнения SQL-запроса");
                    return ResponseEntity.status(500).body(errorResponse);
                }
            }catch (SQLException e) {
                //Ошибка принятый json имел непредпологаемую форму
                System.err.println("Ошибка выполнения запроса: " + e.getMessage());
                Map<String, Object> queryErrorResponse = new LinkedHashMap<>();
                queryErrorResponse.put("status", "error");
                queryErrorResponse.put("error", "Не правильно устроен json");
                queryErrorResponse.put("count_rows", 0);

                queryErrorResponse.put("rows", new ArrayList<>());
                return ResponseEntity.status(500).body(queryErrorResponse);
            }

        }
        catch (SQLException e) {
            // Ошибка подключения
            System.err.println("Ошибка подключения: " + e.getMessage());

            Map<String, Object> errorResponse = new LinkedHashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("error", e.getMessage());
            errorResponse.put("count_rows", 0);
            errorResponse.put("rows", new ArrayList<>());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
}
