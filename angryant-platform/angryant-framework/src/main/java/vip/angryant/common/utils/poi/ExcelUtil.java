package vip.angryant.common.utils.poi;

import com.alibaba.fastjson.JSON;
import org.apache.poi.hssf.usermodel.HSSFDateUtil;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFDataValidation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;
import vip.angryant.common.core.text.Convert;
import vip.angryant.common.exception.CustomException;
import vip.angryant.common.utils.ColumnPermissionUtil;
import vip.angryant.common.utils.DateUtils;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.reflect.ReflectUtils;
import vip.angryant.framework.aspectj.lang.annotation.Excel;
import vip.angryant.framework.aspectj.lang.annotation.Excel.ColumnType;
import vip.angryant.framework.aspectj.lang.annotation.Excel.Type;
import vip.angryant.framework.aspectj.lang.annotation.Excels;
import vip.angryant.framework.config.AngryAntConfig;
import vip.angryant.framework.web.entity.AjaxResult;
import vip.angryant.project.system.entity.SysDictData;
import vip.angryant.project.system.service.IAreaService;
import vip.angryant.project.system.service.ISysDictDataService;
import vip.angryant.project.system.vo.AreaVo;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Excel相关处理
 *
 * @author lgx
 * @date 2020-04-30
 */
@Component
public class ExcelUtil<T> implements ApplicationContextAware {
    /**
     * Excel sheet最大行数，默认65536
     */
    public static final int sheetSize = 65536;
    private static final Logger log = LoggerFactory.getLogger(ExcelUtil.class);

    private static ApplicationContext applicationContext;
    /**
     * 实体对象
     */
    public Class<T> clazz;
    /**
     * 工作表名称
     */
    private String sheetName;

    /**
     * 文件名称前缀
     *
     * @author xhq
     * @date 2021-08-18 15:36
     **/
    private String preFileName = UUID.randomUUID().toString() + "_";
    /**
     * 导出类型（EXPORT:导出数据；IMPORT：导入模板）
     */
    private Type type;
    /**
     * 工作薄对象
     */
    private Workbook wb;
    /**
     * 工作表对象
     */
    private Sheet sheet;
    /**
     * 样式列表
     */
    private Map<String, CellStyle> styles;
    /**
     * 导入导出数据列表
     */
    private List<T> list;

    private List<String> lastColumns;
    /**
     * 注解列表
     */
    private List<Object[]> fields;

    /**
     * 第0行开始读取表头，第1行读取数据 by xhq 20241203
     */
    private int headerRowIndex = 0;

    private boolean isTree = false;
    private int treeRowNum = 2;

    /**
     * 是否导出的模版
     */
    private boolean tem = false;

    public ExcelUtil(Class<T> clazz) {
        this.clazz = clazz;
    }

    /**
     * 新增构造函数 添加表头行数 by xhq 20241203
     *
     * @param clazz
     * @param headerRowIndex
     */
    public ExcelUtil(Class<T> clazz, int headerRowIndex) {
        this.clazz = clazz;
        this.headerRowIndex = headerRowIndex;
    }

    /**
     * @param clazz
     * @param isTree     表头是否树结构
     * @param treeRowNum 表头树结构的行数
     */
    public ExcelUtil(Class<T> clazz, boolean isTree, int treeRowNum) {
        this.clazz = clazz;
        this.isTree = isTree;
        this.treeRowNum = treeRowNum;
        this.headerRowIndex = treeRowNum - 1;
    }

    /**
     * 默认构造函数
     *
     * @param
     * @return
     * @author hqingx@qq.com
     * @date 2022-01-09 12:04
     **/
    public ExcelUtil() {
    }

    /**
     * @param clazz
     * @param preFileName 生成文件名称前缀
     * @return
     * @author xhq
     * @date 2021-08-18 15:39
     **/
    public ExcelUtil(Class<T> clazz, String preFileName) {
        this.clazz = clazz;
        this.preFileName = preFileName;
    }

    /**
     * 解析导出值 0=男,1=女,2=未知
     *
     * @param propertyValue 参数值
     * @param converterExp  翻译注解
     * @return 解析后值
     * @throws Exception
     */
    public static String convertByExp(String propertyValue, String converterExp) throws Exception {
        try {
            String[] convertSource = converterExp.split(",");
            for (String item : convertSource) {
                String[] itemArray = item.split("=");
                if (itemArray[0].equals(propertyValue)) {
                    return itemArray[1];
                }
            }
        } catch (Exception e) {
            throw e;
        }
        return propertyValue;
    }

    /**
     * 反向解析值 男=0,女=1,未知=2
     *
     * @param propertyValue 参数值
     * @param converterExp  翻译注解
     * @return 解析后值
     * @throws Exception
     */
    public static String reverseByExp(String propertyValue, String converterExp) throws Exception {
        try {
            String[] convertSource = converterExp.split(",");
            for (String item : convertSource) {
                String[] itemArray = item.split("=");
                if (itemArray[1].equals(propertyValue)) {
                    return itemArray[0];
                }
            }
        } catch (Exception e) {
            throw e;
        }
        return propertyValue;
    }

    /**
     * 返回字段label
     *
     * @param propertyValue
     * @param converterDict
     * @return java.lang.String
     * @author hqingx@qq.com
     * @date 2022-01-09 11:38
     **/
    public static String reverseByDict(String propertyValue, String converterDict, String defVal) {
        if (StringUtils.isBlank(propertyValue)) {
            return defVal;
        }

        List<String> vs = Arrays.asList(propertyValue.split(","));


        ISysDictDataService dictDataService = applicationContext.getBean(ISysDictDataService.class);
        List<SysDictData> list = dictDataService.listDictByCache(converterDict);

        List<SysDictData> v = list.stream().filter(i -> vs.indexOf(i.getDictLabel()) >= 0).collect(Collectors.toList());
        if (v != null) {
            return v.stream().map(i -> i.getDictValue()).collect(Collectors.joining(","));
        }
        return defVal;

    }

    public static String reverseByArea(String propertyValue, String defVal) {
        if (StringUtils.isBlank(propertyValue)) {
            return defVal;
        }
        IAreaService areaService = applicationContext.getBean(IAreaService.class);
        List<AreaVo> areas = areaService.getAllInCache();
        List<String> areaCodes = Arrays.asList(propertyValue.split(","));
        return areas.stream().filter(i -> areaCodes.contains(i.getCode())).map(i -> i.getName()).collect(Collectors.joining("/"));

    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        ExcelUtil.applicationContext = applicationContext;
    }

    public void init(List<T> list, String sheetName, Type type) {
        if (list == null) {
            list = new ArrayList<T>();
        }
        this.list = list;
        this.sheetName = sheetName;
        this.type = type;
        createExcelField();
        createWorkbook();
    }

    /**
     * 对excel表单默认第一个索引名转换成list
     *
     * @param is 输入流
     * @return 转换后集合
     */
    public List<T> importExcel(InputStream is) throws Exception {
        try {
            return importExcel(StringUtils.EMPTY, is);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("导入模版有误，请重新下载导入模版");
        }
    }

    private Map<String, Object> readHeader(Sheet sheet) {
        // 定义一个map用于存放实体属性关联的列号
        Map<String, Object> cellMap = new LinkedHashMap();
        // 获取表头
        Row heard = sheet.getRow(headerRowIndex);
        for (int i = 0; i < heard.getPhysicalNumberOfCells(); i++) {
            Cell cell = heard.getCell(i);
            if (StringUtils.isNotNull(cell != null)) {
                // 表头名称
                String value = this.getCellValue(heard, i).toString();
                //System.out.println(value);
                // 获取表头对应的实体属性
                Object target = cellMap.get(value);
                // 判断表头对应的实体属性是否已经存在  支持相同的列名，相同的列表会放到List里面，list里面保存对应的列号 add by xhq
                // 如果列名第二次出现相同的列名的时候这里的target 就是list类型的
                if (target != null && target instanceof List) {
                    List<Integer> idxList = (List<Integer>) target;
                    idxList.add(i);
                } else if (target != null && target instanceof Integer) {
                    // 如果是第一次出现相同列名，这里就是int类型，这里会把属性对应的列名改成list，并把旧的和新的列号放到list
                    List<Integer> idxList = new ArrayList();
                    idxList.add(i);
                    idxList.add((Integer) target);
                    cellMap.put(value, idxList);
                } else {
                    // 第一次出现直接关联属性和列号
                    cellMap.put(value, i);
                }
            } else {
                cellMap.put(null, i);
            }
        }

        return cellMap;
    }

    private Map<String, Object> readHeaderTree(Sheet sheet) {

        List<List<String>> headers = new ArrayList<>();
        // 读取所有的表头
        for (int r = 0; r < this.treeRowNum; r++) {
            Row heard = sheet.getRow(r);
            List<String> cells = new ArrayList<>();
            for (int i = 0; i < heard.getPhysicalNumberOfCells(); i++) {
                String value = this.getCellValue(heard, i).toString();
                if (StringUtils.isBlank(value) && cells.size() > 0) {
                    // 如果是空那么取前值
                    cells.add(cells.get(cells.size() - 1));
                } else {
                    cells.add(value);
                }
            }
            headers.add(cells);
        }

        // 定义一个map用于存放实体属性关联的列号
        Map<String, Object> cellMap = new LinkedHashMap();

        int colSize = headers.get(0).size();
        // 反过来遍历，构建一个带树路径的表头
        for (int c = 0; c < colSize; c++) {
            List<String> title = new ArrayList<>();
            for (int i = 0; i < headers.size(); i++) {
                List<String> row = headers.get(i);
                String t = row.get(c);
                if (StringUtils.isNotBlank(t)) {
                    title.add(t);
                }
            }
            cellMap.put(title.stream().collect(Collectors.joining("->")), c);
        }

        return cellMap;
    }

    /**
     * 对excel表单指定表格索引名转换成list
     *
     * @param sheetName 表格索引名
     * @param is        输入流
     * @return 转换后集合
     */
    public List<T> importExcel(String sheetName, InputStream is) throws Exception {
        this.type = Type.IMPORT;
        this.wb = WorkbookFactory.create(is);
        List<T> list = new ArrayList<T>();
        Sheet sheet = null;
        if (StringUtils.isNotEmpty(sheetName)) {
            // 如果指定sheet名,则取指定sheet中的内容.
            sheet = wb.getSheet(sheetName);
        } else {
            // 如果传入的sheet名不存在则默认指向第1个sheet.
            sheet = wb.getSheetAt(0);
        }

        if (sheet == null) {
            throw new IOException("文件sheet不存在");
        }

        //
        int rows = sheet.getPhysicalNumberOfRows();

        if (rows > 0) {
            Map<String, Object> cellMap = null;
            if (!this.isTree) {
                // 定义一个map用于存放实体属性关联的列号
                cellMap = readHeader(sheet);
            } else {
                cellMap = readHeaderTree(sheet);
            }


            // 复制一份表头 add by xhq
            Map<String, Integer> allHeadCellMap = JSON.parseObject(JSON.toJSONString(cellMap), Map.class);
            // 有数据时才处理 得到类的所有field.
            Field[] allFields = clazz.getDeclaredFields();
            // 定义一个map用于存放列的序号和field.
            Map<Integer, Field> fieldsMap = new LinkedHashMap<Integer, Field>();
            for (int col = 0; col < allFields.length; col++) {
                Field field = allFields[col];
                Excel attr = field.getAnnotation(Excel.class);

                if (attr != null && (attr.type() == Type.ALL || attr.type() == type)) {
                    // 设置类的私有字段属性可访问.
                    field.setAccessible(true);
                    Object column = cellMap.get(attr.name());       // column 有可能是 Integer 或者  List<Integet>，List<Integet>对应的是多个相同列名的表格 add by xhq
                    // 如果不存在 可能在Map里面 add by xhq
                    if (column == null) {
                        String pattern = attr.pattern();
                        if (!StringUtils.isBlank(pattern)) {
                            // 此时 field 应该是Map<String,Object> 类型的  add by xhq
                            Pattern r = Pattern.compile(pattern);
                            List<Map.Entry<String, Object>> entry = cellMap.entrySet().stream().filter(en -> r.matcher(en.getKey()).matches()).collect(Collectors.toList());
                            // 把匹配的列匹配到该field上
                            Map<String, Object> finalCellMap = cellMap;
                            entry.stream().forEach(i -> {

                                if (i.getValue() instanceof Integer) {
                                    fieldsMap.put((Integer) i.getValue(), field);   // excel 列对应的字段
                                    finalCellMap.remove(i.getKey());
                                } else if (i.getValue() instanceof List) {
                                    List<Integer> idxList = (List<Integer>) i.getValue();
                                    idxList.stream().forEach(idx -> {
                                        fieldsMap.put(idx, field);
                                    });
                                    finalCellMap.remove(i.getKey());
                                }

                            });
                        }
                    } else {
                        if (field.getType() == List.class) {
                            if (column instanceof Integer) {
                                fieldsMap.put((Integer) column, field);   // excel 列对应的字段
                                cellMap.remove(attr.name());
                            } else if (column instanceof List) {
                                List<Integer> idxList = (List<Integer>) column;
                                idxList.stream().forEach(idx -> {
                                    fieldsMap.put(idx, field);
                                });
                                cellMap.remove(attr.name());
                            }
                        } else {
                            if (column instanceof Integer) {
                                fieldsMap.put((Integer) column, field);   // excel 列对应的字段
                                cellMap.remove(attr.name());
                            } else if (column instanceof List) {
                                List<Integer> idxList = (List<Integer>) column;
                                idxList.stream().forEach(idx -> {
                                    fieldsMap.put(idx, field);
                                });
                                cellMap.remove(attr.name());
                            }
                        }
                    }
                }
            }

            /// 数据开始行
            int dataIndex = headerRowIndex + 1;
            for (int i = dataIndex; i < rows; i++) {
                // 从第2行开始取数据,默认第一行是表头.
                Row row = sheet.getRow(i);
                T entity = null;
                for (Map.Entry<Integer, Field> entry : fieldsMap.entrySet()) {
                    Object val = this.getCellValue(row, entry.getKey());

                    // 如果不存在实例则新建.
                    entity = (entity == null ? clazz.newInstance() : entity);
                    // 从map中得到对应列的field.
                    Field field = fieldsMap.get(entry.getKey());
                    // 取得类型,并根据对象类型设置值.
                    Class<?> fieldType = field.getType();
                    Excel attr = field.getAnnotation(Excel.class);
                    if (String.class == fieldType) {
                        if (attr.trim()) { // add by xhq
                            if (val != null) {
                                val = StringUtils.isNotBlank(val.toString()) ? val.toString().trim() : "";
                            }
                        }

                        String s = Convert.toStr(val);

                        if (StringUtils.endsWith(s, ".0")) {
                            val = StringUtils.substringBefore(s, ".0");
                        } else if (StringUtils.isNotBlank(attr.dictType())) {
                            val = reverseByDict(s, attr.dictType(), "");
                        } else if (attr.area()) {
                            val = reverseByArea(String.valueOf(val), attr.defaultValue());
                        } else {
                            val = Convert.toStr(val);
                        }
                    } else if ((Integer.TYPE == fieldType) || (Integer.class == fieldType)) {
                        val = Convert.toInt(val);
                    } else if ((Long.TYPE == fieldType) || (Long.class == fieldType)) {
                        val = Convert.toLong(val);
                    } else if ((Double.TYPE == fieldType) || (Double.class == fieldType)) {
                        val = Convert.toDouble(val);
                    } else if ((Float.TYPE == fieldType) || (Float.class == fieldType)) {
                        val = Convert.toFloat(val);
                    } else if (BigDecimal.class == fieldType) {
                        val = Convert.toBigDecimal(val);
                    } else if (Date.class == fieldType) {
                        if (val instanceof String) {
                            val = DateUtils.parseDate(val);
                        } else if (val instanceof Double) {
                            val = DateUtil.getJavaDate((Double) val);
                        }
                    } else if (Map.class == fieldType) {

                        String propertyName = field.getName();
                        Map m = ReflectUtils.invokeGetter(entity, propertyName);
                        if (m == null) {
                            m = new LinkedHashMap();
                        }

                        Map.Entry<String, Integer> target = allHeadCellMap.entrySet().stream().filter(e -> e.getValue().equals(entry.getKey())).findFirst().orElse(null);
                        if (target != null) {
                            if (attr.trim() && val != null) { // add by xhq
                                val = StringUtils.isNotBlank(val.toString()) ? val.toString().trim() : "";
                            }
                            ((Map) m).put(target.getKey(), val);
                        }
                        val = m;

                    } else if (List.class == fieldType) {
                        String propertyName = field.getName();
                        List m = ReflectUtils.invokeGetter(entity, propertyName);
                        if (m == null) {
                            m = new ArrayList();
                        }
                        if (attr.trim() && val != null) { // add by xhq
                            val = StringUtils.isNotBlank(val.toString()) ? val.toString().trim() : "";
                        }
                        if (StringUtils.isNotEmpty(attr.dictType())) {
                            val = reverseByDict(String.valueOf(val), attr.dictType(), attr.defaultValue());
                        } else if (attr.area()) {
                            val = reverseByArea(String.valueOf(val), attr.defaultValue());
                        }
                        m.add(val);
                        val = m;

                    }
                    if (StringUtils.isNotNull(fieldType)) {
                        String propertyName = field.getName();
                        if (StringUtils.isNotEmpty(attr.targetAttr())) {
                            propertyName = field.getName() + "." + attr.targetAttr();
                        } else if (StringUtils.isNotEmpty(attr.readConverterExp())) {
                            val = reverseByExp(String.valueOf(val), attr.readConverterExp());
                        }
                        ReflectUtils.invokeSetter(entity, propertyName, val);
                    }
                }
                list.add(entity);
            }
        }
        return list;
    }

    private Object convertVal(Map<Integer, Field> fieldsMap, Object val, Map.Entry<Integer, Field> entry) {
        // 从map中得到对应列的field.
        Field field = fieldsMap.get(entry.getKey());
        // 取得类型,并根据对象类型设置值.
        Class<?> fieldType = field.getType();
        if (String.class == fieldType) {
            Excel attr = field.getAnnotation(Excel.class);

            if (attr.trim() && val != null) { // add by xhq
                val = StringUtils.isNotBlank(val.toString()) ? val.toString().trim() : "";
            }
            String s = Convert.toStr(val);

            if (StringUtils.endsWith(s, ".0")) {
                val = StringUtils.substringBefore(s, ".0");
            } else {
                val = Convert.toStr(val);
            }
        } else if ((Integer.TYPE == fieldType) || (Integer.class == fieldType)) {
            val = Convert.toInt(val);
        } else if ((Long.TYPE == fieldType) || (Long.class == fieldType)) {
            val = Convert.toLong(val);
        } else if ((Double.TYPE == fieldType) || (Double.class == fieldType)) {
            val = Convert.toDouble(val);
        } else if ((Float.TYPE == fieldType) || (Float.class == fieldType)) {
            val = Convert.toFloat(val);
        } else if (BigDecimal.class == fieldType) {
            val = Convert.toBigDecimal(val);
        } else if (Date.class == fieldType) {
            if (val instanceof String) {
                val = DateUtils.parseDate(val);
            } else if (val instanceof Double) {
                val = DateUtil.getJavaDate((Double) val);
            }
        }

        return val;
    }


    /**
     * 对list数据源将其里面的数据导入到excel表单
     *
     * @param list      导出数据集合
     * @param sheetName 工作表的名称
     * @return 结果
     */
    public AjaxResult exportExcel(List<T> list, String sheetName) {
        for (T data :
                list) {
            try {
                ColumnPermissionUtil.handleObject(data);
            } catch (NoSuchMethodException e) {
                throw new RuntimeException(e);
            } catch (InvocationTargetException e) {
                throw new RuntimeException(e);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
        this.init(list, sheetName, Type.EXPORT);
        return exportExcel();
    }

    /**
     * 导出加一列 错误信息
     *
     * @param list      数据
     * @param errList   错误信息 长度应该和list一样
     * @param sheetName
     * @return vip.angryant.framework.web.entity.AjaxResult
     * @author xhq
     * @date 2021-11-26 17:22
     **/
    public AjaxResult exportExcel(List<T> list, List<String> errList, String sheetName) {
        this.init(list, sheetName, Type.EXPORT);
        this.lastColumns = errList;
        return exportExcel();
    }

    /**
     * 对list数据源将其里面的数据导入到excel表单
     *
     * @param sheetName 工作表的名称
     * @return 结果
     */
    public AjaxResult importTemplateExcel(String sheetName) {
        this.init(null, sheetName, Type.IMPORT);
        return exportExcel();
    }


    private static List<List<String>> parseHeaders(Class<?> clazz) {
        List<List<String>> headers = new ArrayList<>();
        for (Field field : clazz.getDeclaredFields()) {
            Excel excelAnnotation = field.getAnnotation(Excel.class);
            if (excelAnnotation != null) {
                String[] levels = excelAnnotation.name().split("->");
                List<String> headerLevels = Arrays.asList(levels);
                headers.add(headerLevels);
            }
        }
        return headers;
    }

    /**
     * 对list数据源将其里面的数据导入到excel表单
     *
     * @return 结果
     */
    public AjaxResult exportExcel() {
        OutputStream out = null;
        try {
            // 取出一共有多少个sheet.
            double sheetNo = Math.ceil(list.size() / sheetSize);
            for (int index = 0; index <= sheetNo; index++) {
                createSheet(sheetNo, index);

                List<List<String>> headers = parseHeaders(this.clazz);
                int maxDepth = headers.stream()
                        .mapToInt(List::size)
                        .max()
                        .orElse(0);

                if (maxDepth == 1) {
                    // 产生一行
                    Row row = sheet.createRow(0);
                    int column = 0;
                    // 写入各个字段的列头名称
                    for (Object[] os : fields) {
                        Field field = (Field) os[0];
                        Excel excel = (Excel) os[1];
                        column = this.createCell(excel, field, row, column);
                    }


                    // 加一列错误信息头 by xhq 2021-11-26
                    if (this.lastColumns != null && !this.lastColumns.isEmpty()) {
                        Cell cell = this.createCell(row, column++, "错误信息");
                        sheet.setColumnWidth(--column, 13000);
                    }

                    if (Type.EXPORT.equals(type)) {
                        fillExcelData(1);
                    }
                } else {

                    List<String> errCol = new ArrayList<>(Collections.nCopies(maxDepth, ""));
                    errCol.set(maxDepth - 1, "错误信息");
                    // 多级表头生成
                    buildTreeHeader(headers);

                    if (Type.EXPORT.equals(type)) {
                        fillExcelData(maxDepth);
                    }
                }


            }
            String filename = encodingFilename(sheetName);
            out = new FileOutputStream(getAbsoluteFile(filename));
            wb.write(out);
            return AjaxResult.success(filename);
        } catch (Exception e) {
            log.error("导入Excel异常{}", e.getMessage());
            throw new CustomException("导入Excel失败，请联系网站管理员！");
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            }
            if (out != null) {
                try {
                    out.close();
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            }
        }
    }

    public void buildTreeHeader(List<List<String>> treePaths) {
        if (treePaths == null || treePaths.isEmpty()) return;

        // 1. 计算最大深度（表头行数）
        int maxDepth = treePaths.stream()
                .mapToInt(List::size)
                .max()
                .orElse(0);

        // 2. 创建表头行（从第0行开始）
        Row[] headerRows = new Row[maxDepth];
        for (int i = 0; i < maxDepth; i++) {
            headerRows[i] = sheet.createRow(i);
        }

        // 3. 构建合并信息映射：深度 -> (值 -> 连续出现次数)
        Map<Integer, Map<String, Integer>> mergeMap = new HashMap<>();
        for (int depth = 0; depth < maxDepth; depth++) {
            mergeMap.put(depth, new LinkedHashMap<>());
        }

        // 4. 填充单元格并记录合并信息
        for (int col = 0; col < treePaths.size(); col++) {
            List<String> path = treePaths.get(col);
            for (int depth = 0; depth < maxDepth; depth++) {
                String value = (depth < path.size()) ? path.get(depth) : "";
                Cell cell = headerRows[depth].createCell(col);
                cell.setCellValue(value);

                // 记录连续相同值的出现次数
                Map<String, Integer> depthMap = mergeMap.get(depth);
                if (depthMap.isEmpty() || !value.equals(getLastKey(depthMap))) {
                    depthMap.put(value, 1);
                } else {
                    depthMap.put(value, depthMap.get(value) + 1);
                }
            }
        }

        // 5. 执行单元格合并
        for (int depth = 0; depth < maxDepth; depth++) {
            int startCol = 0;
            Map<String, Integer> depthMap = mergeMap.get(depth);

            for (Map.Entry<String, Integer> entry : depthMap.entrySet()) {
                int span = entry.getValue();
                if (span > 1) {
                    CellRangeAddress region = new CellRangeAddress(
                            depth,    // 起始行
                            depth,    // 结束行（同行为水平合并）
                            startCol, // 起始列
                            startCol + span - 1  // 结束列
                    );
                    sheet.addMergedRegion(region);
                    // 设置合并后单元格居中
                    Cell cell = headerRows[depth].getCell(startCol);
                    CellStyle style = wb.createCellStyle();
                    style.setAlignment(HorizontalAlignment.CENTER);
                    style.setVerticalAlignment(VerticalAlignment.CENTER);
                    cell.setCellStyle(style);
                }

                startCol += span;
            }
        }


        // 6. 自动调整列宽
//        for (int i = 0; i < treePaths.size();  i++) {
//            sheet.autoSizeColumn(i);
//        }
    }

    // 获取LinkedHashMap最后一个key（保持插入顺序）
    private String getLastKey(Map<String, Integer> map) {
        if (map.isEmpty()) return null;
        return new ArrayList<>(map.keySet()).get(map.size() - 1);
    }

    /**
     * 填充excel数据
     *
     * @param rowStart 数据开始行数
     */
    public void fillExcelData(int rowStart) throws Exception {
        int startNo = rowStart;
        for (int i = 0; i < list.size(); i++) {
            Row row = sheet.createRow(i + startNo);
            // 得到导出对象.
            T vo = (T) list.get(i);
            AtomicInteger column = new AtomicInteger();
            for (Object[] os : fields) {
                Field field = (Field) os[0];
                Excel excel = (Excel) os[1];
                // 设置实体类私有属性可访问
                field.setAccessible(true);

                if (field.getType() == Map.class) {

                    // 用于读取对象中的属性
                    Map<String, Object> value = (Map) getTargetValue(vo, field, excel);
                    if (value == null) {
                        continue;
                    }
                    Row finalRow = row;

                    List<String> ks = new ArrayList<>();

                    for (Object o : this.list) {
                        field.setAccessible(true);
                        Map<String, Object> m = ReflectUtils.invokeGetter(o, field.getName());
                        ks.addAll(m.keySet());
                    }

                    ks = ks.stream().distinct().collect(Collectors.toList());

                    ks.stream().forEach(m -> {
                        int finalColumn = column.get();
                        Cell cell = finalRow.createCell(finalColumn);
                        cell.setCellStyle(styles.get("data"));

                        Object v = value.containsKey(m) ? value.get(m) : "";

                        String dateFormat = excel.dateFormat();
                        String readConverterExp = excel.readConverterExp();
                        if (StringUtils.isNotEmpty(dateFormat) && StringUtils.isNotNull(v)) {
                            cell.setCellValue(DateUtils.parseDateToStr(dateFormat, (Date) v));
                        } else if (StringUtils.isNotEmpty(readConverterExp) && StringUtils.isNotNull(v)) {
                            try {
                                cell.setCellValue(convertByExp(String.valueOf(v), readConverterExp));
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else {
                            // 设置列类型
                            setCellVo(v, excel, cell);
                        }

                        column.getAndIncrement();
                    });


                } else if (field.getType() == List.class) {
                    // 用于读取对象中的属性
                    List<Object> value = (List) getTargetValue(vo, field, excel);
                    if (value == null) {
                        continue;
                    }
                    Row finalRow = row;
                    value.stream().forEach(m -> {
                        int finalColumn = column.get();
                        Cell cell = finalRow.createCell(finalColumn);
                        cell.setCellStyle(styles.get("data"));

                        Object v = m;

                        String dateFormat = excel.dateFormat();
                        String readConverterExp = excel.readConverterExp();
                        if (StringUtils.isNotEmpty(dateFormat) && StringUtils.isNotNull(v)) {
                            cell.setCellValue(DateUtils.parseDateToStr(dateFormat, (Date) v));
                        } else if (StringUtils.isNotEmpty(readConverterExp) && StringUtils.isNotNull(v)) {
                            try {
                                cell.setCellValue(convertByExp(String.valueOf(v), readConverterExp));
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else {
                            // 设置列类型
                            setCellVo(v, excel, cell);
                        }

                        column.getAndIncrement();
                    });
                } else {
                    this.addCell(excel, row, vo, field, column.getAndIncrement());
                }
            }
            // 是否要在最后一行加上错误信息  add by xhq  2021-11-25
            if (this.lastColumns != null && !this.lastColumns.isEmpty()) {
                String msg = this.lastColumns.get(i);
                this.addCell(row, msg, column.getAndIncrement());
            }
        }
    }

    /**
     * 创建表格样式
     *
     * @param wb 工作薄对象
     * @return 样式列表
     */
    private Map<String, CellStyle> createStyles(Workbook wb) {
        // 写入各条记录,每条记录对应excel表中的一行
        Map<String, CellStyle> styles = new LinkedHashMap<String, CellStyle>();
        CellStyle style = wb.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderRight(BorderStyle.THIN);
        style.setRightBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
        style.setBorderLeft(BorderStyle.THIN);
        style.setLeftBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
        style.setBorderTop(BorderStyle.THIN);
        style.setTopBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
        style.setBorderBottom(BorderStyle.THIN);
        style.setBottomBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());

        Font dataFont = wb.createFont();
        dataFont.setFontName("Arial");
        dataFont.setFontHeightInPoints((short) 10);
        style.setFont(dataFont);
        styles.put("data", style);

        style = wb.createCellStyle();
        style.cloneStyleFrom(styles.get("data"));
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setFillForegroundColor(IndexedColors.GREY_50_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font headerFont = wb.createFont();
        headerFont.setFontName("Arial");
        headerFont.setFontHeightInPoints((short) 10);
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(headerFont);
        styles.put("header", style);

        return styles;
    }

    /**
     * 创建单元格
     */
    public Cell createCell(Excel attr, Row row, int column) {
        // 创建列
        Cell cell = row.createCell(column);
        // 写入列信息
        cell.setCellValue(attr.name());
        setDataValidation(attr, row, column);
        cell.setCellStyle(styles.get("header"));
        return cell;
    }

    /**
     * @param attr
     * @param field
     * @param row
     * @param column
     * @return org.apache.poi.ss.usermodel.Cell
     * @author hqingx@qq.com
     * @date 2022-02-24 21:28
     **/
    public int createCell(Excel attr, Field field, Row row, int column) {
        AtomicInteger c = new AtomicInteger(column);
        // 如果字段是Map的
        if (field.getType() == Map.class) {
            if (!this.list.isEmpty()) {
                List<String> ks = new ArrayList<>();

                for (Object o : this.list) {
                    field.setAccessible(true);
                    Map<String, Object> m = ReflectUtils.invokeGetter(o, field.getName());
                    ks.addAll(m.keySet());
                }

                ks = ks.stream().distinct().collect(Collectors.toList());

                ks.stream().forEach(i -> {
                    Cell cell1 = row.createCell(c.get());
                    // 写入列信息
                    cell1.setCellValue(i);
                    setDataValidation(attr, row, c.get());
                    cell1.setCellStyle(styles.get("header"));
                    c.getAndIncrement();
                });

            } else {
                // 如果是空列表 那么可能是导出模版，这是应该展示默认的列表（Map）
                String[] mapTitles = attr.mapTitles();
                for (String t : mapTitles) {
                    Cell cell1 = row.createCell(c.get());
                    // 写入列信息
                    cell1.setCellValue(t);
                    setDataValidation(attr, row, c.get());
                    cell1.setCellStyle(styles.get("header"));
                    c.getAndIncrement();
                }

            }

        } else if (field.getType() == List.class) {
            if (!this.list.isEmpty()) {
                T o = this.list.get(0);
                field.setAccessible(true);
                List<Object> m = ReflectUtils.invokeGetter(o, field.getName());
                if (m == null) {
                    return column;
                }
                m.stream().forEach(i -> {
                    Cell cell1 = row.createCell(c.get());
                    // 写入列信息
                    cell1.setCellValue(attr.name());
                    setDataValidation(attr, row, c.get());
                    cell1.setCellStyle(styles.get("header"));
                    c.getAndIncrement();
                });
            } else {
                // 如果是空列表 那么可能是导出模版，这是应该展示默认的列表（Map）
                String[] mapTitles = attr.mapTitles();
                for (String t : mapTitles) {
                    Cell cell1 = row.createCell(c.get());
                    // 写入列信息
                    cell1.setCellValue(t);
                    setDataValidation(attr, row, c.get());
                    cell1.setCellStyle(styles.get("header"));
                    c.getAndIncrement();
                }

            }
        } else {
            // 创建列
            Cell cell = row.createCell(column);
            // 写入列信息
            cell.setCellValue(attr.name());
            setDataValidation(attr, row, column);
            cell.setCellStyle(styles.get("header"));
            c.getAndIncrement();
        }

        return c.get();
    }

    /**
     * 创建单元格
     */
    public Cell createCell(Row row, int column, String val) {
        // 创建列
        Cell cell = row.createCell(column);
        // 写入列信息
        cell.setCellValue(val);
        setDataValidation(row, column);
        cell.setCellStyle(styles.get("header"));
        return cell;
    }

    /**
     * 设置单元格信息
     *
     * @param value 单元格值
     * @param attr  注解相关
     * @param cell  单元格信息
     */
    public void setCellVo(Object value, Excel attr, Cell cell) {
        if (ColumnType.STRING == attr.cellType()) {
            cell.setCellType(CellType.STRING);
            cell.setCellValue(StringUtils.isNull(value) ? attr.defaultValue() : value + attr.suffix());
        } else if (ColumnType.NUMERIC == attr.cellType()) {
            cell.setCellType(CellType.NUMERIC);
            cell.setCellValue(Integer.parseInt(value + ""));
        }
    }

    /**
     * 创建表格样式
     */
    public void setDataValidation(Excel attr, Row row, int column) {
        if (attr.name().indexOf("注：") >= 0) {
            sheet.setColumnWidth(column, 6000);
        } else {
            // 设置列宽
            sheet.setColumnWidth(column, (int) ((attr.width() + 0.72) * 256));
            row.setHeight((short) (attr.height() * 20));
        }
        // 如果设置了提示信息则鼠标放上去提示.
        if (StringUtils.isNotEmpty(attr.prompt())) {
            // 这里默认设了2-101列提示.
            setXSSFPrompt(sheet, "", attr.prompt(), 1, Integer.MAX_VALUE, column, column);
        }

        if (StringUtils.isNotEmpty(attr.dateFormat())) {
            // 这里默认设了2-101列提示.
//            setXSSFPrompt(sheet, "", attr.prompt(), 1, Integer.MAX_VALUE, column, column);
            CellStyle hssfCellStyleDate = wb.createCellStyle();
            DataFormat df = wb.createDataFormat(); // 此处设置数据格式
            hssfCellStyleDate.setDataFormat(df.getFormat(attr.dateFormat()));//
            DataValidationHelper helper = sheet.getDataValidationHelper();
            DataValidationConstraint constraint = helper.createCustomConstraint("DD1");
            CellRangeAddressList regions = new CellRangeAddressList(1, Integer.MAX_VALUE, column, column);
            DataValidation dataValidation = helper.createValidation(constraint, regions);

            // 输入无效值时是否显示错误框
            dataValidation.setShowErrorBox(true);
            // 验证输入数据是否真确
            dataValidation.setSuppressDropDownArrow(true);
            // 设置无效值时 是否弹出提示框
            dataValidation.setShowPromptBox(true);
            // 设置提示框内容 createPromptBox
            // 设置无效值时的提示框内容 createErrorBox
            dataValidation.createPromptBox("温馨提示", "请输入[" + attr.dateFormat() + "]格式日期！！！");

            sheet.addValidationData(dataValidation);
        }

        // 如果设置了combo属性则本列只能选择不能输入
        if (attr.combo().length > 0) {
            // 这里默认设了2-101行只能选择不能输入.
            if (attr.dictTypeValidation()) {
                setXSSFValidation(sheet, attr.combo(), 1, 100000, column, column);
            }
        } else if (StringUtils.isNotBlank(attr.dictType())) {
            ISysDictDataService dictDataService = applicationContext.getBean(ISysDictDataService.class);
            List<SysDictData> dictList = dictDataService.listDictByCache(attr.dictType());
            if (!dictList.isEmpty()) {
                List<String> labels = dictList.stream().map(i -> i.getDictLabel()).collect(Collectors.toList());
                String[] ls = labels.toArray(new String[labels.size()]);
                if (attr.dictTypeValidation()) {
                    setXSSFValidation(sheet, ls, 1, 100000, column, column);
                }
            }
        }
    }

    /**
     * 创建表格样式
     */
    public void setDataValidation(Row row, int column) {
        // 设置列宽
        sheet.setColumnWidth(column, 20 * 256);
        row.setHeight((short) 280);

    }

    /**
     * 添加单元格
     */
    public Cell addCell(Excel attr, Row row, T vo, Field field, int column) {
        Cell cell = null;
        try {
            // 设置行高
            row.setHeight((short) (attr.height() * 20));
            // 根据Excel中设置情况决定是否导出,有些情况需要保持为空,希望用户填写这一列.
            if (attr.isExport()) {
                // 创建cell
                cell = row.createCell(column);
                cell.setCellStyle(styles.get("data"));

                // 用于读取对象中的属性
                Object value = getTargetValue(vo, field, attr);
                String dateFormat = attr.dateFormat();
                String readConverterExp = attr.readConverterExp();
                if (StringUtils.isNotEmpty(dateFormat) && StringUtils.isNotNull(value)) {
                    try {
                        if (value instanceof String) {
                            cell.setCellValue((String) value);
                        } else if (value instanceof Date) {
                            cell.setCellValue(DateUtils.parseDateToStr(dateFormat, (Date) value));
                        }
                    } catch (ClassCastException e) {
                        cell.setCellValue((Date) value);
                    }
                } else if (StringUtils.isNotEmpty(readConverterExp) && StringUtils.isNotNull(value)) {
                    cell.setCellValue(convertByExp(String.valueOf(value), readConverterExp));
                } else {
                    // 设置列类型
                    setCellVo(value, attr, cell);
                }
            }
        } catch (Exception e) {
            log.error("导出Excel失败{}", e);
        }
        return cell;
    }

    /**
     * 添加单元格
     */
    public Cell addCell(Row row, String msg, int column) {
        Cell cell = null;
        try {
            // 设置行高
            row.setHeight((short) (280));
            // 根据Excel中设置情况决定是否导出,有些情况需要保持为空,希望用户填写这一列.
            // 创建cell
            cell = row.createCell(column);
            cell.setCellStyle(styles.get("data"));

            cell.setCellType(CellType.STRING);
            cell.setCellValue(msg);
        } catch (Exception e) {
            log.error("导出Excel失败{}", e);
        }
        return cell;
    }

    /**
     * 设置 POI XSSFSheet 单元格提示
     *
     * @param sheet         表单
     * @param promptTitle   提示标题
     * @param promptContent 提示内容
     * @param firstRow      开始行
     * @param endRow        结束行
     * @param firstCol      开始列
     * @param endCol        结束列
     */
    public void setXSSFPrompt(Sheet sheet, String promptTitle, String promptContent, int firstRow, int endRow,
                              int firstCol, int endCol) {
        DataValidationHelper helper = sheet.getDataValidationHelper();
        DataValidationConstraint constraint = helper.createCustomConstraint("DD1");
        CellRangeAddressList regions = new CellRangeAddressList(firstRow, endRow, firstCol, endCol);
        DataValidation dataValidation = helper.createValidation(constraint, regions);
        dataValidation.createPromptBox(promptTitle, promptContent);
        dataValidation.setShowPromptBox(true);
        sheet.addValidationData(dataValidation);
    }

    /**
     * 设置某些列的值只能输入预制的数据,显示下拉框.
     *
     * @param sheet    要设置的sheet.
     * @param textlist 下拉框显示的内容
     * @param firstRow 开始行
     * @param endRow   结束行
     * @param firstCol 开始列
     * @param endCol   结束列
     * @return 设置好的sheet.
     */
    public void setXSSFValidation(Sheet sheet, String[] textlist, int firstRow, int endRow, int firstCol, int endCol) {
        DataValidationHelper helper = sheet.getDataValidationHelper();
        // 加载下拉列表内容
        DataValidationConstraint constraint = helper.createExplicitListConstraint(textlist);
        // 设置数据有效性加载在哪个单元格上,四个参数分别是：起始行、终止行、起始列、终止列
        CellRangeAddressList regions = new CellRangeAddressList(firstRow, endRow, firstCol, endCol);
        // 数据有效性对象
        DataValidation dataValidation = helper.createValidation(constraint, regions);
        // 处理Excel兼容性问题
        if (dataValidation instanceof XSSFDataValidation) {
            dataValidation.setSuppressDropDownArrow(true);
            dataValidation.setShowErrorBox(true);
        } else {
            dataValidation.setSuppressDropDownArrow(false);
        }

        sheet.addValidationData(dataValidation);
    }

    /**
     * 编码文件名
     */
    public String encodingFilename(String filename) {
        filename = preFileName + filename + ".xlsx";
        return filename;
    }


    /**
     * 获取下载路径
     *
     * @param filename 文件名称
     */
    public String getAbsoluteFile(String filename) {
        String downloadPath = AngryAntConfig.getDownloadPath() + filename;
        File desc = new File(downloadPath);
        if (!desc.getParentFile().exists()) {
            desc.getParentFile().mkdirs();
        }
        return downloadPath;
    }

    /**
     * 获取bean中的属性值
     *
     * @param vo    实体对象
     * @param field 字段
     * @param excel 注解
     * @return 最终的属性值
     * @throws Exception
     */
    private Object getTargetValue(T vo, Field field, Excel excel) throws Exception {
        Object o = field.get(vo);
        if (StringUtils.isNotEmpty(excel.targetAttr())) {
            String target = excel.targetAttr();
            if (target.indexOf(".") > -1) {
                String[] targets = target.split("[.]");
                for (String name : targets) {
                    o = getValue(o, name);
                }
            } else {
                o = getValue(o, target);
            }
        } else if (StringUtils.isNotBlank(excel.dictType()) && o != null && StringUtils.isNotBlank(o.toString())) {
            ISysDictDataService dictDataService = applicationContext.getBean(ISysDictDataService.class);
            List<SysDictData> list = dictDataService.listDictByCache(excel.dictType());

            Object finalO = o;
            Optional<SysDictData> optional = list.stream().filter(i -> i.getDictValue().equalsIgnoreCase(finalO.toString())).findFirst();
            if (optional.isPresent()) {
                return optional.get().getDictLabel();
            } else {
                return o;
            }
        } else if (excel.area()) {
            return reverseByArea(o == null ? "" : o.toString(), "");
        }
        return o;
    }

    /**
     * 以类的属性的get方法方法形式获取值
     *
     * @param o
     * @param name
     * @return value
     * @throws Exception
     */
    private Object getValue(Object o, String name) throws Exception {
        if (StringUtils.isNotEmpty(name)) {
            Class<?> clazz = o.getClass();
            String methodName = "get" + name.substring(0, 1).toUpperCase() + name.substring(1);
            Method method = clazz.getMethod(methodName);
            o = method.invoke(o);
        }
        return o;
    }

    /**
     * 得到所有定义字段 表头
     */
    private void createExcelField() {
        // 表头
        this.fields = new ArrayList();
        List<Field> tempFields = new ArrayList();  // 临时定义的存在实体的所有字段
        tempFields.addAll(Arrays.asList(clazz.getSuperclass().getDeclaredFields()));
        tempFields.addAll(Arrays.asList(clazz.getDeclaredFields()));
        for (Field field : tempFields) {
            // 单注解
            if (field.isAnnotationPresent(Excel.class)) {
                putToField(field, field.getAnnotation(Excel.class));
            }

            // 多注解
            if (field.isAnnotationPresent(Excels.class)) {
                Excels attrs = field.getAnnotation(Excels.class);
                Excel[] excels = attrs.value();
                for (Excel excel : excels) {
                    putToField(field, excel);
                }
            }
        }


    }

    /**
     * 放到字段集合中
     */
    private void putToField(Field field, Excel attr) {
        if (attr != null && (attr.type() == Type.ALL || attr.type() == type)) {
            this.fields.add(new Object[]{field, attr});
        }
    }

    /**
     * 创建一个工作簿
     */
    public void createWorkbook() {
        this.wb = new SXSSFWorkbook(500);
    }

    /**
     * 创建工作表
     *
     * @param sheetNo sheet数量
     * @param index   序号
     */
    public void createSheet(double sheetNo, int index) {
        this.sheet = wb.createSheet();
        this.styles = createStyles(wb);
        // 设置工作表的名称.
        if (sheetNo == 0) {
            wb.setSheetName(index, sheetName);
        } else {
            wb.setSheetName(index, sheetName + index);
        }
    }

    /**
     * 获取单元格值
     *
     * @param row    获取的行
     * @param column 获取单元格列号
     * @return 单元格值
     */
    public Object getCellValue(Row row, int column) {
        if (row == null) {
            return row;
        }
        Object val = "";
        try {
            Cell cell = row.getCell(column);
            if (cell != null) {
                if (cell.getCellTypeEnum() == CellType.NUMERIC || cell.getCellTypeEnum() == CellType.FORMULA) {
                    val = cell.getNumericCellValue();
                    if (HSSFDateUtil.isCellDateFormatted(cell)) {
                        val = DateUtil.getJavaDate((Double) val); // POI Excel 日期格式转换
                    } else {
                        if ((Double) val % 1 > 0) {
                            val = new DecimalFormat("0.00").format(val);
                        } else {
                            val = new DecimalFormat("0").format(val);
                        }
                    }
                } else if (cell.getCellTypeEnum() == CellType.STRING) {
                    val = cell.getStringCellValue();
                } else if (cell.getCellTypeEnum() == CellType.BOOLEAN) {
                    val = cell.getBooleanCellValue();
                } else if (cell.getCellTypeEnum() == CellType.ERROR) {
                    val = cell.getErrorCellValue();
                }

            }
        } catch (Exception e) {
            return val;
        }
        return val;
    }

    /**
     * 获取sheet名称
     *
     * @param index
     * @return java.lang.String
     * @author xhq
     * @date 2021-04-23 18:30
     **/
    public String getSheetName(int index) {
        return this.wb.getSheetAt(index).getSheetName();
    }

    /**
     * 导出Excel到输出流
     *
     * @param list         数据列表
     * @param sheetName    工作表名称
     * @param outputStream 输出流
     */
    public void exportExcelToStream(List<T> list, String sheetName, OutputStream outputStream) {
        this.init(list, sheetName, Type.EXPORT);
        try {
            // 取出一共有多少个sheet
            double sheetNo = Math.ceil(list.size() / sheetSize);
            for (int index = 0; index <= sheetNo; index++) {
                createSheet(sheetNo, index);

                // 生成表头和数据
                // 产生一行
                Row row = sheet.createRow(0);
                int column = 0;
                // 写入各个字段的列头名称
                for (Object[] os : fields) {
                    Excel excel = (Excel) os[1];
                    this.createCell(excel, row, column++);
                }

                if (Type.EXPORT.equals(type)) {
                    fillExcelData(1);
                }
            }

            // 直接写入输出流
            wb.write(outputStream);
        } catch (Exception e) {
            log.error("导出Excel异常{}", e.getMessage());
            throw new CustomException("导出Excel失败，请联系网站管理员！");
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            }
        }
    }
}
