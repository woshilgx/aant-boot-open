import type { SystemDeptApiModel } from "#/api/system/dept";

/**
 * 将扁平数据转换为树形结构
 * @param flatData 扁平数据数组
 * @param idKey 节点ID字段名，默认为 'deptId'
 * @param parentKey 父节点ID字段名，默认为 'parentId'
 * @param childrenKey 子节点字段名，默认为 'children'
 * @param rootParentValue 根节点的父ID值，默认为 '0'
 * @returns 树形结构数据
 */
export const convertToTree = <T = SystemDeptApiModel>(
  flatData: T[],
  idKey: string = 'deptId',
  parentKey: string = 'parentId',
  childrenKey: string = 'children',
  rootParentValue: string | number = '0'
): T[] => {
  const result: T[] = [];
  const map: Record<string, any> = {};
  
  // 首先将所有节点存储到map中
  flatData.forEach(item => {
    map[item[idKey]] = { ...item, [childrenKey]: [] };
  });
  
  // 构建树形结构
  flatData.forEach(item => {
    const parentId = item[parentKey];
    if (parentId === rootParentValue || !parentId) {
      // 根节点
      result.push(map[item[idKey]]);
    } else {
      // 子节点，添加到父节点的children中
      const parent = map[parentId];
      if (parent) {
        parent[childrenKey].push(map[item[idKey]]);
      } else {
        // 如果父节点不存在，则作为根节点
        result.push(map[item[idKey]]);
      }
    }
  });
  
  return result;
};

/**
 * 查找树节点路径
 * @param tree 树数据
 * @param id 要查找的节点ID
 * @param idKey ID字段名，默认为 'deptId'
 * @param childrenKey 子节点字段名，默认为 'children'
 * @returns 节点路径数组
 */
export const findTreePath = <T = SystemDeptApiModel>(
  tree: T[],
  id: string | number,
  idKey: string = 'deptId',
  childrenKey: string = 'children'
): T[] => {
  const path: T[] = [];
  
  const find = (nodes: T[], targetId: string | number): boolean => {
    for (const node of nodes) {
      path.push(node);
      
      if (node[idKey] === targetId) {
        return true;
      }
      
      if (node[childrenKey] && node[childrenKey].length > 0) {
        if (find(node[childrenKey], targetId)) {
          return true;
        }
      }
      
      path.pop();
    }
    
    return false;
  };
  
  find(tree, id);
  return path;
};