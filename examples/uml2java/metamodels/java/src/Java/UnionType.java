/**
 */
package Java;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Union Type</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Java.UnionType#getAlternatives <em>Alternatives</em>}</li>
 * </ul>
 *
 * @see Java.JavaPackage#getUnionType()
 * @model
 * @generated
 */
public interface UnionType extends Type {
	/**
	 * Returns the value of the '<em><b>Alternatives</b></em>' containment reference list.
	 * The list contents are of type {@link Java.ClassOrInterfaceType}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Alternatives</em>' containment reference list.
	 * @see Java.JavaPackage#getUnionType_Alternatives()
	 * @model containment="true" lower="2"
	 * @generated
	 */
	EList<ClassOrInterfaceType> getAlternatives();

} // UnionType
