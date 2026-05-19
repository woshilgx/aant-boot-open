import { requestClient } from '#/api/request';

export namespace DemoComponentsApiModel {

	export interface TreeNode {
	  id: string;
	  name: string;
	  parentId: string;
	}

};

//获取后端测试数据
export const getTreeSelect = () => {
  return requestClient.get<DemoComponentsApiModel.TreeNode>('/demo/components/getTreeSelect', {
    params: {}
  });
};