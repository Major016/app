import React, { useEffect, useRef, useState } from 'react'
import {Button} from 'antd';
import AceEditor from 'react-ace'
import 'ace-builds/src-noconflict/mode-python.js'
import 'ace-builds/src-noconflict/theme-xcode.js'
import 'ace-builds/src-noconflict/ext-searchbox.js'
import 'ace-builds/src-noconflict/ext-language_tools.js'

const PythonCodeMirror = (props: any) => {
  const editorInstance = useRef<any>() // 获取编辑器实例
  const { defaultValue, onChange, completers, codeValue, codeDisable, analysisPython, clickVisible} = props
  const [placeholder, setPlaceholder] = useState('');

  const complete = (editor: any) => {
    editor.completers = [
      // 自己的代码提示
      // {
      //   getCompletions: function (
      //     editor: any,
      //     session: any,
      //     pos: any,
      //     prefix: any,
      //     callback: any
      //   ) {
      //     callback(null, completers)
      //   },
      // },
      // 编辑器的代码提示
      ...editor.completers,
    ]
  }

  useEffect(() => {
    // !动态改变编辑器的代码提示，必须重新设置
    complete(editorInstance.current.editor)
  }, [completers])


  return (
    <>
      {clickVisible ? <div className={'staticAnalysisClassName'}>【注意：请去掉首行代码的缩进（Tab键 - 选中代码整体向后缩进一个制表符；Shift+Tab键 - 选中代码整体向前缩进一个制表符）】</div> : ''}
    <AceEditor
      ref={editorInstance}
      placeholder={placeholder}
      mode="python"
      theme="xcode"
      name="UNIQUE_ID_OF_DIV"
      fontSize={14}
      defaultValue={defaultValue}
      value={codeValue}
      editorProps={{
        $blockScrolling: false,
      }}
      height="300px"
      width="auto"
      readOnly={codeDisable===0 || codeDisable===1}
      onChange={onChange}
      // onPaste={onChange}
      onLoad={complete}
      showPrintMargin={false}
      showGutter={true}
      highlightActiveLine={true}
      setOptions={{
        useWorker: false,
        enableBasicAutocompletion: true,
        enableLiveAutocompletion: true,
        enableSnippets: true,
        showLineNumbers: true,
        tabSize: 4,
      }}
    />
      {clickVisible ? <div className={'staticAnalysisClassName'}>
        *请点击
        <Button type="primary" size={"small"} danger onClick={analysisPython}>解析</Button>完成对自定义脚本的解析</div> : ''}
    </>
  )
}

export default PythonCodeMirror
