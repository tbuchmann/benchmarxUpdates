/**
 */
package Java;

import org.eclipse.emf.common.util.EList;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Array Creation</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Java.ArrayCreation#getComponentType <em>Component Type</em>}</li>
 *   <li>{@link Java.ArrayCreation#getDimensions <em>Dimensions</em>}</li>
 *   <li>{@link Java.ArrayCreation#getDimensionExpressions <em>Dimension Expressions</em>}</li>
 *   <li>{@link Java.ArrayCreation#getArrayInitializer <em>Array Initializer</em>}</li>
 * </ul>
 *
 * @see Java.JavaPackage#getArrayCreation()
 * @model
 * @generated
 */
public interface ArrayCreation extends Expression {
	/**
	 * Returns the value of the '<em><b>Component Type</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Component Type</em>' containment reference.
	 * @see #setComponentType(Type)
	 * @see Java.JavaPackage#getArrayCreation_ComponentType()
	 * @model containment="true" required="true"
	 * @generated
	 */
	Type getComponentType();

	/**
	 * Sets the value of the '{@link Java.ArrayCreation#getComponentType <em>Component Type</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Component Type</em>' containment reference.
	 * @see #getComponentType()
	 * @generated
	 */
	void setComponentType(Type value);

	/**
	 * Returns the value of the '<em><b>Dimensions</b></em>' attribute.
	 * The default value is <code>"1"</code>.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Dimensions</em>' attribute.
	 * @see #setDimensions(int)
	 * @see Java.JavaPackage#getArrayCreation_Dimensions()
	 * @model default="1"
	 * @generated
	 */
	int getDimensions();

	/**
	 * Sets the value of the '{@link Java.ArrayCreation#getDimensions <em>Dimensions</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Dimensions</em>' attribute.
	 * @see #getDimensions()
	 * @generated
	 */
	void setDimensions(int value);

	/**
	 * Returns the value of the '<em><b>Dimension Expressions</b></em>' containment reference list.
	 * The list contents are of type {@link Java.Expression}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Dimension Expressions</em>' containment reference list.
	 * @see Java.JavaPackage#getArrayCreation_DimensionExpressions()
	 * @model containment="true"
	 * @generated
	 */
	EList<Expression> getDimensionExpressions();

	/**
	 * Returns the value of the '<em><b>Array Initializer</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Array Initializer</em>' containment reference.
	 * @see #setArrayInitializer(ArrayInitializer)
	 * @see Java.JavaPackage#getArrayCreation_ArrayInitializer()
	 * @model containment="true"
	 * @generated
	 */
	ArrayInitializer getArrayInitializer();

	/**
	 * Sets the value of the '{@link Java.ArrayCreation#getArrayInitializer <em>Array Initializer</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Array Initializer</em>' containment reference.
	 * @see #getArrayInitializer()
	 * @generated
	 */
	void setArrayInitializer(ArrayInitializer value);

} // ArrayCreation
