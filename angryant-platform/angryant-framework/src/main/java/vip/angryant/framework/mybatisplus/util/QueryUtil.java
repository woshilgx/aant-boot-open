package vip.angryant.framework.mybatisplus.util;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import vip.angryant.common.utils.StringUtils;
import vip.angryant.common.utils.sql.SqlUtil;
import vip.angryant.framework.mybatisplus.BetweenType;
import vip.angryant.framework.mybatisplus.annotation.*;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * QueryWrapper 工具类
 *
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年08月08日 22:53:00
 */
@Slf4j
public class QueryUtil {


    public static QueryWrapper buildWrapper(Object param) {
        return buildWrapper(null, param);
    }

    public static QueryWrapper buildWrapper(QueryWrapper<Serializable> wrapper, Object param) {
        if (wrapper == null) {
            wrapper = new QueryWrapper();
        }
        try {
            List<Field> fields = getAllFields(param.getClass(), new ArrayList<>());
            for (Field field : fields) {
                boolean accessible = field.isAccessible();
                field.setAccessible(true);
                Object val = null;
                try {
                    val = field.get(param);
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
                if (val == null) {
                    field.setAccessible(accessible);
                    continue;
                }

                if (StringUtils.isBlank(val.toString())) {
                    field.setAccessible(accessible);
                    continue;
                }

                if (val instanceof Collection && ((Collection) val).isEmpty()) {
                    field.setAccessible(accessible);
                    continue;
                }


                Object finalVal1 = val;

                Eq eq = field.getAnnotation(Eq.class);
                Between between = field.getAnnotation(Between.class);
                Compare compare = field.getAnnotation(Compare.class);
                NotBetween notBetween = field.getAnnotation(NotBetween.class);
                Exists exists = field.getAnnotation(Exists.class);
                NotExists notExists = field.getAnnotation(NotExists.class);
                Ge ge = field.getAnnotation(Ge.class);
                Gt gt = field.getAnnotation(Gt.class);
                Le le = field.getAnnotation(Le.class);
                LeftLike leftLike = field.getAnnotation(LeftLike.class);
                RightLike rightLike = field.getAnnotation(RightLike.class);

                Like like = field.getAnnotation(Like.class);
                NotLike notLike = field.getAnnotation(NotLike.class);
                IsNotNull isNotNull = field.getAnnotation(IsNotNull.class);
                IsNull isnull = field.getAnnotation(IsNull.class);
                IsEmpty isEmpty = field.getAnnotation(IsEmpty.class);
                Lt lt = field.getAnnotation(Lt.class);
                Apply apply = field.getAnnotation(Apply.class);
                Ne ne = field.getAnnotation(Ne.class);
                In in = field.getAnnotation(In.class);
                NotIn notIn = field.getAnnotation(NotIn.class);
                boolean flag = eq != null || between != null || notBetween != null || exists != null || notExists != null || ge != null || gt != null || le != null || leftLike != null || rightLike != null || like != null || notLike != null || isNotNull != null || isnull !=
                        null || lt != null || apply != null || ne != null || in != null || notIn != null || compare != null || isEmpty != null;
                ;

                wrapper.and(flag, w -> {
                    if (compare != null) {
                        String logic = compare.logic();
                        logic = StringUtils.isBlank(logic) ? "and" : logic;
                        String propName = StringUtils.isNotBlank(compare.propName()) ? compare.propName() : StringUtils.toUnderScoreCase(field.getName());
                        if (finalVal1 instanceof String) {
                            String[] vs = ((String) finalVal1).split(",");
                            if (vs.length != 2) {
                                throw new RuntimeException("查询注解@Compare 值错误，如果是字符串格式应为：exp,value ，其中exp为eq,ge,gt,lt,le，value为数字 ");
                            }
                            if ("eq".equalsIgnoreCase(vs[0])) {
                                if ("and".equalsIgnoreCase(logic)) {
                                    w.eq(propName, vs[1]);
                                } else {
                                    w.or().eq(propName, vs[1]);
                                }
                            } else if ("ge".equalsIgnoreCase(vs[0])) {
                                if ("and".equalsIgnoreCase(logic)) {
                                    w.ge(propName, vs[1]);
                                } else {
                                    w.or().ge(propName, vs[1]);
                                }
                            } else if ("gt".equalsIgnoreCase(vs[0])) {
                                if ("and".equalsIgnoreCase(logic)) {
                                    w.gt(propName, vs[1]);
                                } else {
                                    w.or().gt(propName, vs[1]);
                                }
                            } else if ("le".equalsIgnoreCase(vs[0])) {
                                if ("and".equalsIgnoreCase(logic)) {
                                    w.le(propName, vs[1]);
                                } else {
                                    w.or().le(propName, vs[1]);
                                }
                            } else if ("lt".equalsIgnoreCase(vs[0])) {
                                if ("and".equalsIgnoreCase(logic)) {
                                    w.lt(propName, vs[1]);
                                } else {
                                    w.or().lt(propName, vs[1]);
                                }
                            } else {
                                throw new RuntimeException("查询注解@Compare 值错误，如果是字符串格式应为：exp,value ，其中exp为eq,ge,gt,lt,le，value为数字 ");
                            }

                        } else if (finalVal1 instanceof List) {
                            List vs = (List) finalVal1;
                            if (vs.size() != 2) {
                                throw new RuntimeException("查询注解@Compare 值错误，如果是集合List ,第一个元素应为eq,ge,gt,lt,le，第二个元素应为数字 ");
                            }

                            String exp = (String) vs.get(0);
                            if ("eq".equalsIgnoreCase(exp)) {
                                if ("and".equalsIgnoreCase(logic)) {
                                    w.eq(propName, vs.get(1));
                                } else {
                                    w.or().eq(propName, vs.get(1));
                                }
                            } else if ("ge".equalsIgnoreCase(exp)) {
                                if ("and".equalsIgnoreCase(logic)) {
                                    w.ge(propName, vs.get(1));
                                } else {
                                    w.or().ge(propName, vs.get(1));
                                }
                            } else if ("gt".equalsIgnoreCase(exp)) {
                                if ("and".equalsIgnoreCase(logic)) {
                                    w.gt(propName, vs.get(1));
                                } else {
                                    w.or().gt(propName, vs.get(1));
                                }
                            } else if ("le".equalsIgnoreCase(exp)) {
                                if ("and".equalsIgnoreCase(logic)) {
                                    w.le(propName, vs.get(1));
                                } else {
                                    w.or().le(propName, vs.get(1));
                                }
                            } else if ("lt".equalsIgnoreCase(exp)) {
                                if ("and".equalsIgnoreCase(logic)) {
                                    w.lt(propName, vs.get(1));
                                } else {
                                    w.or().lt(propName, vs.get(1));
                                }
                            } else {
                                throw new RuntimeException("查询注解@Compare 值错误，如果是集合List ,第一个元素应为eq,ge,gt,lt,le，第二个元素应为数字 ");
                            }
                        }

                    }

                    if (eq != null) {
                        String logic = eq.logic();
                        logic = StringUtils.isBlank(logic) ? "and" : logic;
                        String propName = StringUtils.isNotBlank(eq.propName()) ? eq.propName() : StringUtils.toUnderScoreCase(field.getName());
                        if ("and".equalsIgnoreCase(logic)) {
                            w.eq(propName, finalVal1);
                        } else {
                            w.or().eq(propName, finalVal1);
                        }
                    }


                    if (between != null) {
                        String logic = between.logic();
                        logic = StringUtils.isBlank(logic) ? "and" : logic;
                        String propName = StringUtils.isNotBlank(between.propName()) ? between.propName() : StringUtils.toUnderScoreCase(field.getName());
                        if (finalVal1 instanceof List) {
                            List<Object> target = (List<Object>) finalVal1;
                            if (target != null && target.size() == 2) {
                                if(between.type().equals(BetweenType.DATE)){
                                    if ("and".equalsIgnoreCase(logic)) {
                                        if(between.add1Date()){
                                            w.apply(propName + " between {0} and date_add({1},interval  1 day)", target.get(0),  target.get(1));
                                        }else{
                                            w.apply(propName + " between {0} and {1}", target.get(0),  target.get(1));
                                        }
                                    } else {
                                        if(between.add1Date()){
                                            w.or().apply(propName + " between {0} and date_add({1},interval  1 day)", target.get(0), target.get(1));
                                        }else{
                                            w.or().apply(propName + " between {0} and {1}", target.get(0), target.get(1));
                                        }
                                    }
                                }else if(between.type().equals(BetweenType.NUMBER)){
                                    if ("and".equalsIgnoreCase(logic)) {
                                        w.between(propName , target.get(0),  target.get(1));
                                    } else {
                                        w.or().between(propName, target.get(0), target.get(1));
                                    }
                                }

                            } else {
                                throw new RuntimeException("@Between 参数List 至少只要2个元素，当前只有" + target.size() + "个");
                            }
                        } else if (finalVal1 instanceof Object[]) {
                            Object[] target = (Object[]) finalVal1;
                            if (target != null && target.length == 2) {
                                w.between(propName, target[0], target[1]);
                            } else {
                                throw new RuntimeException("@Between 参数List 至少只要2个元素，当前只有" + target.length + "个");
                            }
                        } else {
                            throw new RuntimeException("@Between 参数错误");
                        }
                    }


                    if (notBetween != null) {
                        String logic = notBetween.logic();
                        logic = StringUtils.isBlank(logic) ? "and" : logic;
                        String propName = StringUtils.isNotBlank(notBetween.propName()) ? notBetween.propName() : StringUtils.toUnderScoreCase(field.getName());
                        if (finalVal1 instanceof List) {
                            List<Object> target = (List<Object>) finalVal1;
                            if (target != null && target.size() == 2) {
                                if ("and".equalsIgnoreCase(logic)) {
                                    w.notBetween(propName, target.get(0), target.get(1));
                                } else {
                                    w.or().notBetween(propName, target.get(0), target.get(1));
                                }

                            }
                        } else if (finalVal1 instanceof Object[]) {
                            Object[] target = (Object[]) finalVal1;
                            if (target != null && target.length == 2) {

                                if ("and".equalsIgnoreCase(logic)) {
                                    w.notBetween(propName, target[0], target[1]);
                                } else {
                                    w.or().notBetween(propName, target[0], target[1]);
                                }
                            }
                        }
                    }


                    if (exists != null) {
                        String logic = exists.logic();
                        logic = StringUtils.isBlank(logic) ? "and" : logic;
                        if ("and".equalsIgnoreCase(logic)) {
                            w.exists((String) finalVal1);
                        } else {
                            w.or().exists((String) finalVal1);
                        }
                    }


                    if (notExists != null) {
                        String logic = notExists.logic();
                        logic = StringUtils.isBlank(logic) ? "and" : logic;
                        if ("and".equalsIgnoreCase(logic)) {
                            w.notExists((String) finalVal1);
                        } else {
                            w.or().notExists((String) finalVal1);
                        }
                    }


                    if (ge != null) {
                        String logic = ge.logic();
                        logic = StringUtils.isBlank(logic) ? "and" : logic;
                        String propName = StringUtils.isNotBlank(ge.propName()) ? ge.propName() : StringUtils.toUnderScoreCase(field.getName());
                        if ("and".equalsIgnoreCase(logic)) {
                            w.ge(propName, finalVal1);
                        } else {
                            w.or().ge(propName, finalVal1);
                        }
                    }

                    if (gt != null) {
                        String logic = gt.logic();
                        logic = StringUtils.isBlank(logic) ? "and" : logic;
                        String propName = StringUtils.isNotBlank(gt.propName()) ? gt.propName() : StringUtils.toUnderScoreCase(field.getName());


                        if ("and".equalsIgnoreCase(logic)) {
                            w.ge(propName, finalVal1);
                        } else {
                            w.or().ge(propName, finalVal1);
                        }
                    }

                    if (le != null) {
                        String logic = le.logic();
                        logic = StringUtils.isBlank(logic) ? "and" : logic;
                        String propName = StringUtils.isNotBlank(le.propName()) ? le.propName() : StringUtils.toUnderScoreCase(field.getName());
                        if ("and".equalsIgnoreCase(logic)) {
                            w.le(propName, finalVal1);
                        } else {
                            w.or().le(propName, finalVal1);
                        }
                    }

                    if (leftLike != null) {
                        String logic = leftLike.logic();
                        logic = StringUtils.isBlank(logic) ? "and" : logic;
                        String propName = StringUtils.isNotBlank(leftLike.propName()) ? leftLike.propName() : StringUtils.toUnderScoreCase(field.getName());

                        if ("and".equalsIgnoreCase(logic)) {
                            w.likeLeft(propName, finalVal1);
                        } else {
                            w.or().likeLeft(propName, finalVal1);
                        }
                    }

                    if (rightLike != null) {
                        String logic = rightLike.logic();
                        logic = StringUtils.isBlank(logic) ? "and" : logic;
                        String propName = StringUtils.isNotBlank(rightLike.propName()) ? rightLike.propName() : StringUtils.toUnderScoreCase(field.getName());

                        if ("and".equalsIgnoreCase(logic)) {
                            w.likeRight(propName, finalVal1);
                        } else {
                            w.or().likeRight(propName, finalVal1);
                        }
                    }

                    if (like != null) {
                        String logic = like.logic();
                        logic = StringUtils.isBlank(logic) ? "and" : logic;
                        String propName = StringUtils.isNotBlank(like.propName()) ? like.propName() : StringUtils.toUnderScoreCase(field.getName());

                        if ("and".equalsIgnoreCase(logic)) {
                            w.like(propName, finalVal1);
                        } else {
                            w.or().like(propName, finalVal1);
                        }
                    }

                    if (notLike != null) {
                        String logic = notLike.logic();
                        logic = StringUtils.isBlank(logic) ? "and" : logic;
                        String propName = StringUtils.isNotBlank(notLike.propName()) ? notLike.propName() : StringUtils.toUnderScoreCase(field.getName());

                        if ("and".equalsIgnoreCase(logic)) {
                            w.notLike(propName, finalVal1);
                        } else {
                            w.or().notLike(propName, finalVal1);
                        }
                    }

                    if (isNotNull != null) {
                        String logic = isNotNull.logic();
                        logic = StringUtils.isBlank(logic) ? "and" : logic;
                        String propName = StringUtils.isNotBlank(isNotNull.propName()) ? isNotNull.propName() : StringUtils.toUnderScoreCase(field.getName());

                        if ("and".equalsIgnoreCase(logic)) {
                            w.isNotNull(propName);
                        } else {
                            w.or().isNotNull(propName);
                        }
                    }

                    if (isnull != null) {
                        String logic = isnull.logic();
                        logic = StringUtils.isBlank(logic) ? "and" : logic;
                        String propName = StringUtils.isNotBlank(isnull.propName()) ? isnull.propName() : StringUtils.toUnderScoreCase(field.getName());

                        if ("and".equalsIgnoreCase(logic)) {
                            w.isNull(propName);
                        } else {
                            w.or().isNull(propName);
                        }
                    }

                    if (isEmpty != null) {
                        String logic = isEmpty.logic();
                        logic = StringUtils.isBlank(logic) ? "and" : logic;
                        String propName = StringUtils.isNotBlank(isEmpty.propName()) ? isEmpty.propName() : StringUtils.toUnderScoreCase(field.getName());

                        if ("and".equalsIgnoreCase(logic)) {
                            w.and(ew->ew.isNull(propName).or().eq(propName,""));
                        } else {
                            w.or().isNull(propName).or().eq(propName,"");
                        }
                    }

                    if (lt != null) {
                        String logic = lt.logic();
                        logic = StringUtils.isBlank(logic) ? "and" : logic;
                        String propName = StringUtils.isNotBlank(lt.propName()) ? lt.propName() : StringUtils.toUnderScoreCase(field.getName());
                        if ("and".equalsIgnoreCase(logic)) {
                            w.lt(propName, finalVal1);
                        } else {
                            w.or().lt(propName, finalVal1);
                        }
                    }

                    if (apply != null) {
                        String logic = apply.logic();
                        logic = StringUtils.isBlank(logic) ? "and" : logic;
                        String sql = apply.sql();
                        if (StringUtils.isNotBlank(sql)) {
                            if (finalVal1 instanceof Object[]) {
                                if ("and".equalsIgnoreCase(logic)) {
                                    w.apply(sql, (Object[]) finalVal1);
                                } else {
                                    w.or().apply(sql, (Object[]) finalVal1);
                                }
                            } else if (finalVal1 instanceof List) {
                                if ("and".equalsIgnoreCase(logic)) {
                                    w.apply(sql, ((List<String>) finalVal1).toArray());
                                } else {
                                    w.or().apply(sql, ((List<String>) finalVal1).toArray());
                                }
                            }  else {
                                if ("and".equalsIgnoreCase(logic)) {
                                    w.apply(sql, finalVal1);
                                } else {
                                    w.or().apply(sql, finalVal1);
                                }
                            }
                        }
                    }

                    if (ne != null) {
                        String logic = ne.logic();
                        logic = StringUtils.isBlank(logic) ? "and" : logic;
                        String propName = StringUtils.isNotBlank(ne.propName()) ? ne.propName() : StringUtils.toUnderScoreCase(field.getName());
                        if ("and".equalsIgnoreCase(logic)) {
                            w.ne(propName, finalVal1);
                        } else {
                            w.or().ne(propName, finalVal1);
                        }
                    }

                    if (in != null) {
                        String logic = in.logic();
                        logic = StringUtils.isBlank(logic) ? "and" : logic;
                        String propName = StringUtils.isNotBlank(in.propName()) ? in.propName() : StringUtils.toUnderScoreCase(field.getName());
                        if (finalVal1 instanceof List) {
                            List<Object> target = (List<Object>) finalVal1;
                            if (!target.isEmpty()) {
                                if ("and".equalsIgnoreCase(logic)) {
                                    w.in(propName, target);
                                } else {
                                    w.or().in(propName, target);
                                }
                            }

                        } else if (finalVal1 instanceof Object[]) {
                            Object[] target = (Object[]) finalVal1;
                            if ("and".equalsIgnoreCase(logic)) {
                                w.in(propName, target);
                            } else {
                                w.or().in(propName, target);
                            }
                        }
                    }

                    if (notIn != null) {
                        String logic = notIn.logic();
                        logic = StringUtils.isBlank(logic) ? "and" : logic;
                        String propName = StringUtils.isNotBlank(notIn.propName()) ? notIn.propName() : StringUtils.toUnderScoreCase(field.getName());
                        if (finalVal1 instanceof List) {
                            List<Object> target = (List<Object>) finalVal1;

                            if ("and".equalsIgnoreCase(logic)) {
                                w.notIn(propName, target);
                            } else {
                                w.or().notIn(propName, target);
                            }
                        } else if (finalVal1 instanceof Object[]) {
                            Object[] target = (Object[]) finalVal1;

                            if ("and".equalsIgnoreCase(logic)) {
                                w.notIn(propName, target);
                            } else {
                                w.or().notIn(propName, target);
                            }
                        }
                    }

                    field.setAccessible(accessible);
                });

            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return wrapper;
    }


    public static List<Field> getAllFields(Class clazz, List<Field> fields) {
        if (clazz != null) {
            fields.addAll(Arrays.asList(clazz.getDeclaredFields()));
            getAllFields(clazz.getSuperclass(), fields);
        }
        return fields;
    }
}
