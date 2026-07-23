package cn.caijiajia.htestauto.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/11/4 19:59
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NodeResp {

    private String key;

    private String title;

    private List<NodeResp> children;

    public NodeResp addChildren(NodeResp nodeResp){
        if(null == children){
            children = new ArrayList<>();
        }
        this.children.add(nodeResp);
        return this;
    }

    public NodeResp obtainNode(String nodeKey){
        if(this.key.equals(nodeKey)){
            return this;
        }
        if(this.children == null || this.children.size() == 0){
            return null;
        }
        for (NodeResp child : this.children) {
            NodeResp obtainNode=child.obtainNode(nodeKey);
            if(null !=obtainNode){
                return obtainNode;
            }
        }
        return null;
    }

    public void removeChild(String endNodeKey,List<String> parentNodeKey){
        if(this.children == null || this.children.size() == 0){
            return;
        }
        if(endNodeKey.equals(key)){
            return;
        }
        for (int i = this.children.size()-1; i >=0; i--) {
            NodeResp nodeResp = this.children.get(i);
            if(!parentNodeKey.contains(nodeResp.getKey())){
                this.children.remove(i);
            }else{
                nodeResp.removeChild(endNodeKey,parentNodeKey);
            }
        }
    }

    public List<NodeResp> findAllFinalNode(){
        List<NodeResp> all = new ArrayList<NodeResp>();
        if(this.children == null || this.children.size() == 0){
            all.add(this);
            return all;
        }
        for (NodeResp child : this.children) {
            List<NodeResp> children = child.getChildren();
            if( children== null || children.size() ==0){
                all.add(child);
            }else{
                all.addAll(child.findAllFinalNode());
            }
        }
        return all;
    }

    public List<NodeResp> findOrgChildNode(String orgId,String searchKey){
        List<NodeResp> all = new ArrayList<NodeResp>();
        if(orgId.equals(key)){
            if(this.children == null || this.children.size() == 0){
                return all;
            }
            for (NodeResp child : this.children) {
                if(null != searchKey && child.title.indexOf(searchKey) > -1){
                    all.add(child);
                }
            }
            return all;
        }

        if(this.children == null || this.children.size() == 0){
            return all;
        }
        for (NodeResp child : this.children) {
            all=child.findOrgChildNode(orgId,searchKey);
            if(null != all && all.size()>0){
                return all;
            }
        }
        return all;
    }
}
