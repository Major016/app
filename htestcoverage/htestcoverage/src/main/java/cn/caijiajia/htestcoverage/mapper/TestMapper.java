/**
 * Caijiajia confidential
 * 
 * Copyright (C) 2019 Shanghai Shuhe Co., Ltd. All rights reserved.
 * 
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd. 
 */
package cn.caijiajia.htestcoverage.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author machao
 *
 */
@Mapper
public interface TestMapper {
	
	String simpleQuery(@Param ("userId") int userId);

	List<Integer> pageQuery(@Param ("pageNum") int pageNum, @Param ("pageSize") int pageSize);
}
