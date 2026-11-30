/**
 */
package Java;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Class Or Interface Type</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Java.ClassOrInterfaceType#getName <em>Name</em>}</li>
 *   <li>{@link Java.ClassOrInterfaceType#getTypeArguments <em>Type Arguments</em>}</li>
 * </ul>
 *
 * @see Java.JavaPackage#getClassOrInterfaceType()
 * @model
 * @generated
 */
public interface ClassOrInterfaceType extends Type {
	/**
	 * Returns the value of the '<em><b>Name</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * <!-- begin-model-doc -->
	 * Simple name, or qualified name for a type reference without imports (e.g. 'java.util.List').
	 * <!-- end-model-doc -->
	 * @return the value of the '<em>Name</em>' attribute.
	 * @see #setName(String)
	 * @see Java.JavaPackage#getClassOrInterfaceType_Name()
	 * @model
	 * @generated
	 */
	String getName();

	/**
	 * Sets the value of the '{@link Java.ClassOrInterfaceType#getName <em>Name</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Name</em>' attribute.
	 * @see #getName()
	 * @generated
	 */
	void setName(String value);

	/**
	 * Returns the value of the '<em><b>Type Arguments</b></em>' containment reference list.
	 * The list contents are of type {@link Java.TypeArgument}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Type Arguments</em>' containment reference list.
	 * @see Java.JavaPackage#getClassOrInterfaceType_TypeArguments()
	 * @model containment="true"
	 * @generated
	 */
	EList<TypeArgument> getTypeArguments();

} // ClassOrInterfaceType
